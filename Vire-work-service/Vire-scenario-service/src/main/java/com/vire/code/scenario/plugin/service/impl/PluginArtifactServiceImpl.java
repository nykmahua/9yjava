package com.vire.code.scenario.plugin.service.impl;

import com.baomidou.lock.annotation.Lock4j;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.common.InputStreamMultipartFile;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.TaskFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.LambdaQueryWrapperUtil;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.aspect.DownloadsCounter;
import com.vire.code.scenario.common.entity.form.MultiDimRatingSaveRequest;
import com.vire.code.scenario.common.entity.vo.AvgRatingsGetResp;
import com.vire.code.scenario.common.service.IDownloadsCounterService;
import com.vire.code.scenario.common.service.IFileTrackerService;
import com.vire.code.scenario.common.service.IRatingService;
import com.vire.code.scenario.config.CustomerLockExecutor;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.vo.ModelLibraryVo;
import com.vire.code.scenario.module.service.IModelCategoryFormService;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.utils.ModelImportUtil;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactInfoModifyRequest;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactUploadRequest;
import com.vire.code.scenario.plugin.entity.model.PluginArtifact;
import com.vire.code.scenario.plugin.entity.vo.*;
import com.vire.code.scenario.plugin.mapper.PluginArtifactMapper;
import com.vire.code.scenario.plugin.service.IPluginArtifactGroupService;
import com.vire.code.scenario.plugin.service.IPluginArtifactService;
import com.vire.code.scenario.plugin.util.plugin.DefaultEngineManager;
import com.vire.code.scenario.plugin.util.plugin.PluginInfo;
import com.vire.code.scenario.plugin.util.plugin.PluginInfoReader;
import com.vire.code.scenario.plugin.util.plugin.PluginManager;
import com.vire.code.scenario.version.entity.model.Version;
import com.vire.code.scenario.version.entity.vo.VersionVo;
import com.vire.code.scenario.version.service.VersionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.vire.code.scenario.common.constant.Constant.*;
import static com.vire.code.scenario.version.constant.VersionConstant.TYPE_PLUGIN_ARTIFACT;

@Slf4j
@Service
public class PluginArtifactServiceImpl extends ServiceImpl<PluginArtifactMapper, PluginArtifact>
        implements IPluginArtifactService {

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private VersionService versionService;

    @Autowired
    private IDownloadsCounterService downloadsCounterService;

    @Autowired
    private IRatingService ratingService;

    @Autowired
    private IPluginArtifactGroupService pluginArtifactGroupService;

    @Value(value = "${ewx.bin-path}")
    private String ewxDir;

    @Autowired
    private IFileTrackerService fileTrackerService;

    @Autowired
    private TaskFeignClient taskFeignClient;

    @Autowired
    private IModelCategoryFormService modelCategoryFormService;

    @Autowired
    private IModelLibraryService modelLibraryService;

    private final static String BUCKET_PLUGIN_ARTIFACT = "plugin-artifact";

    @Override
    public PluginArtifactVo getArtifactById(Long id) {
        PluginArtifact artifact = baseMapper.selectById(id);
        if (artifact == null) {
            throw new ServiceException("插件制品不存在");
        }
        PluginArtifactVo artifactVo = new PluginArtifactVo();
        BeanUtils.copyProperties(artifact, artifactVo);

        Long coverFileId = artifact.getCoverFileId();
        if (coverFileId != null) {
            String proxyUrl = ResultHandleUtil.handle(() -> minioFeignClient.getFileUrl(coverFileId),
                    "获取代理地址失败");
            artifactVo.setCoverUrl(proxyUrl);
        }

        int downloads = downloadsCounterService.getDownloads(DOWNLOADS_COUNTER_PLUGIN_ARTIFACT, id);
        artifactVo.setDownloads(downloads);

        AvgRatingsGetResp.Rating ratings = ratingService.getAvgRatings(RATING_TYPE_PLUGIN_ARTIFACT, id);
        artifactVo.setRatings(ratings.getRating());
        artifactVo.setRatingsUserCount(ratings.getRatingsUserCount());

        List<VersionVo> versions = versionService.getVersions(id, TYPE_PLUGIN_ARTIFACT, artifact.getVersionId());
        artifactVo.setVersions(versions);

        return artifactVo;
    }

    @Override
    public PluginArtifactWithGroupGetResponse getArtifactsWithGroup(String keyword) {
        LambdaQueryWrapper<PluginArtifact> query = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            LambdaQueryWrapperUtil.likeIgnoreCase(query, "name", keyword);
        }

        List<PluginArtifact> eArtifacts = baseMapper.selectList(query);

        HashSet<Long> versionIds = new HashSet<>();
        for (PluginArtifact a : eArtifacts) {
            Long versionId = a.getVersionId();
            Long installedVersionId = a.getInstalledVersionId();

            if (versionId != null) {
                versionIds.add(a.getVersionId());
            }

            if (installedVersionId != null) {
                versionIds.add(a.getInstalledVersionId());
            }
        }
        Map<Long, VersionVo> versions = versionService.getVersions(new ArrayList<>(versionIds), TYPE_PLUGIN_ARTIFACT);

        List<PluginArtifactWithGroupGetResponse.Artifact> artifactVoList = eArtifacts.stream().map(eArtifact -> {
            PluginArtifactWithGroupGetResponse.Artifact artifact = new PluginArtifactWithGroupGetResponse.Artifact();
            BeanUtils.copyProperties(eArtifact, artifact);
            Long installedVersionId = eArtifact.getInstalledVersionId();
            if (eArtifact.getInstalledVersionId() != null) {
                artifact.setInstalled(true);
                VersionVo installedVersion = versions.get(installedVersionId);
                artifact.setInstalledVersionNumber(installedVersion.getVersionNumber());
                artifact.setInstalledVersion(installedVersion);
            }
            artifact.setLatestVersion(versions.get(artifact.getVersionId()));
            return artifact;
        }).collect(Collectors.toList());

        List<PluginArtifactGroupVo> groups = pluginArtifactGroupService.getAllGroups();
        List<PluginArtifactWithGroupGetResponse.Group> groupVoList = groups.stream().map(g -> {
            PluginArtifactWithGroupGetResponse.Group group = new PluginArtifactWithGroupGetResponse.Group();
            group.setId(g.getId());
            group.setName(g.getName());
            return group;
        }).collect(Collectors.toList());

        Map<Long, List<PluginArtifactWithGroupGetResponse.Artifact>> artifactMap = new HashMap<>();
        artifactVoList.forEach(artifact -> {
            List<PluginArtifactWithGroupGetResponse.Artifact> artifacts = artifactMap.get(artifact.getGroupId());
            if (artifacts == null) {
                artifacts = new ArrayList<>();
            }
            artifacts.add(artifact);
            artifactMap.put(artifact.getGroupId(), artifacts);
        });

        for (PluginArtifactWithGroupGetResponse.Group group : groupVoList) {
            group.setArtifacts(artifactMap.get(group.getId()));
        }

        PluginArtifactWithGroupGetResponse response = new PluginArtifactWithGroupGetResponse();
        response.setGroups(groupVoList);

        return response;
    }

    @Override
    public PluginArtifactReadmeGetResponse getReadme(Long id) throws IOException {
        PluginArtifact artifact = baseMapper.selectById(id);
        if (artifact == null) {
            throw new ServiceException("插件制品不存在");
        }

        Version version = versionService.getById(artifact.getVersionId());
        if (version == null || version.getArtifactFileId() == null) {
            throw new ServiceException("插件制品不存在");
        }

        PluginArtifactReadmeGetResponse resp = new PluginArtifactReadmeGetResponse();
        InputStream is = minioFeignClient.downloadFile(version.getArtifactFileId());

        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(is)) {
            ZipArchiveEntry zipEntry;
            while ((zipEntry = zis.getNextZipEntry()) != null) {
                String name = zipEntry.getName();
                if (StringUtils.containsIgnoreCase(name, "readme.md")) {
                    String text = IOUtils.toString(zis, StandardCharsets.UTF_8);
                    resp.setText(handleMarkdownImg(id, text));
                    break;
                }
            }
        }

        return resp;
    }

    Pattern markdownImgPicRegexp =
            Pattern.compile("!\\[[^]]*]\\((?<filename>.*?)(?=[\")])(?<optionalpart>\".*\")?\\)");

    private String handleMarkdownImg(Long id, String text) throws UnsupportedEncodingException {
        StringBuffer sb = new StringBuffer();
        Matcher matcher = markdownImgPicRegexp.matcher(text);
        while (matcher.find()) {
            String filename = matcher.group("filename");
            if (filename == null || StringUtils.startsWithAny(filename, "http", "https", "/")) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }
            String newUrl = "/plugin-service/plugin-artifact/" + id + "/readme/image?path=" + URLEncoder.encode(filename, "utf-8");
            String newTag = matcher.group(0).replace(filename, newUrl);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(newTag));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    @Override
    public void getReadmeImages(Long id, String path, OutputStream os) throws IOException {
        PluginArtifact artifact = baseMapper.selectById(id);
        if (artifact == null) {
            throw new ServiceException("插件制品不存在");
        }

        Version version = versionService.getById(artifact.getVersionId());
        if (version == null || version.getArtifactFileId() == null) {
            throw new ServiceException("插件制品不存在");
        }

        InputStream is = minioFeignClient.downloadFile(version.getArtifactFileId());
        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(is)) {
            ZipArchiveEntry zipEntry;
            while ((zipEntry = zis.getNextZipEntry()) != null) {
                String name = zipEntry.getName();
                if (StringUtils.containsIgnoreCase(name, path)) {
                    IOUtils.copy(zis, os);
                    break;
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PluginArtifactUploadResponse upload(PluginArtifactUploadRequest request) {
        MinioFileCommonVo uploadedFile = ResultHandleUtil.handle(() ->
                minioFeignClient.addFile(BUCKET_PLUGIN_ARTIFACT, request.getFile()), "插件制品文件上传失败");
        PluginInfo pluginInfo;
        try {
            InputStream artifactFile = minioFeignClient.downloadFile(uploadedFile.getId());
            pluginInfo = PluginInfoReader.read(artifactFile);
        } catch (IOException e) {
            log.error("获取插件信息失败", e);
            throw new ServiceException("获取插件信息失败");
        }

        if (pluginInfo == null) {
            throw new ServiceException("插件格式错误");
        }

        PluginArtifact pluginArtifact = savePluginArtifact(uploadedFile.getId(), request.getGroupId(), pluginInfo);

        PluginArtifactUploadResponse response = new PluginArtifactUploadResponse();
        response.setId(pluginArtifact.getId());
        response.setPluginId(pluginInfo.getId());
        response.setName(pluginInfo.getName());
        response.setAuthor(pluginInfo.getAuthor());
        response.setVersion(pluginInfo.getVersion());
        response.setDescription(pluginInfo.getDescription());

        return response;
    }

    private PluginArtifact getByPluginId(String pluginId) {
        return baseMapper.selectOne(Wrappers.<PluginArtifact>lambdaQuery()
                .eq(PluginArtifact::getPluginId, pluginId)
        );
    }

    private PluginArtifact savePluginArtifact(Long artifactFileId, Long groupId, PluginInfo pluginInfo) {
        PluginArtifact artifact = getByPluginId(pluginInfo.getId());
        if (artifact == null) {
            artifact = new PluginArtifact();
        }

        // 制品封面
        Long coverFileId = null;
        byte[] coverData = pluginInfo.getCoverData();
        if (coverData != null) {
            InputStream is = new ByteArrayInputStream(coverData);
            String cover = pluginInfo.getCover();
            String[] coverPathParts = StringUtils.split(cover, "/");
            String coverName = coverPathParts[coverPathParts.length - 1];
            InputStreamMultipartFile file = new InputStreamMultipartFile("file", is, coverName, coverData.length);
            if (StringUtils.endsWith(coverName, ".j")) {
                file.setContentType("image/jpeg");
            } else if (StringUtils.endsWith(coverName, ".p")) {
                file.setContentType("image/png");
            }
            MinioFileCommonVo coverFile = ResultHandleUtil.handle(() -> minioFeignClient.addFile(BUCKET_PLUGIN_ARTIFACT, file),
                    "封面文件保存失败");
            coverFileId = coverFile.getId();
        }

        // 保存制品
        artifact.setPluginId(pluginInfo.getId());
        artifact.setName(pluginInfo.getName());
        artifact.setAuthor(pluginInfo.getAuthor());
        artifact.setDescription(pluginInfo.getDescription());
        artifact.setGroupId(groupId);
        artifact.setCoverFileId(coverFileId);
        if (artifact.getId() == null) {
            save(artifact);
        }

        // 创建版本
        Long artifactId = artifact.getId();
        String publisher = pluginInfo.getAuthor();
        String versionNumber = pluginInfo.getVersion();
        String changelog = pluginInfo.getChangelog();
        Version createdVersion = createVersion(artifactId, artifactFileId, publisher, versionNumber, changelog);

        // 更新插件版本
        artifact.setVersionId(createdVersion.getId());
        updateById(artifact);

        return artifact;
    }

    private Version createVersion(Long artifactId, Long artifactFileId, String publisher, String versionNumber, String changelog) {
        Version version = versionService.getVersion(TYPE_PLUGIN_ARTIFACT, artifactId, versionNumber);
        if (version != null) {
            throw new ServiceException("版本【" + versionNumber + "】已存在");
        } else {
            version = new Version();
        }

        version.setArtifactFileId(artifactFileId);
        version.setPublisher(publisher);
        version.setPublisherId(LoginUtil.currentUserId());
        version.setPublishTime(LocalDateTime.now());
        version.setVersionNumber(versionNumber);
        version.setChangeLog(changelog);
        version.setType(TYPE_PLUGIN_ARTIFACT);
        version.setBusinessId(artifactId);
        versionService.createVersion(version);

        return version;
    }

    @Override
    public void modifyArtifactInfo(long id, PluginArtifactInfoModifyRequest request) {
        PluginArtifact pluginArtifact = baseMapper.selectById(id);
        if (pluginArtifact == null) {
            throw new ServiceException("插件制品不存在");
        }

        BeanUtils.copyProperties(request, pluginArtifact);

        baseMapper.updateById(pluginArtifact);
    }

    @Lock4j(name = CustomerLockExecutor.PLUGIN_LOCK, keys = {"#id"}, acquireTimeout = 60000L)
    @Override
    public void removeArtifact(Long id) {
        versionService.removeAllVersions(id, TYPE_PLUGIN_ARTIFACT);
        baseMapper.deleteById(id);
    }

    @DownloadsCounter(bisFieldName = "id", type = DOWNLOADS_COUNTER_PLUGIN_ARTIFACT)
    @Override
    public String download(long id, Long versionId, OutputStream os) {
        String pluginName = "";
        if (versionId == null) {
            PluginArtifact pluginArtifact = baseMapper.selectById(id);
            if (pluginArtifact == null) {
                throw new ServiceException("插件制品不存在");
            }
            versionId = pluginArtifact.getVersionId();
            pluginName = pluginArtifact.getName();
        }

        Version version = versionService.getById(versionId);
        if (version == null) {
            throw new ServiceException("插件制品文件不存在");
        }

        String versionNumber = version.getVersionNumber();

        Long artifactFileId = version.getArtifactFileId();
        if (artifactFileId == null) {
            throw new ServiceException("插件制品文件不存在");
        }

        try {
            InputStream is = minioFeignClient.downloadFile(artifactFileId);
            IOUtils.copy(is, os);
        } catch (Exception e) {
            log.error("制品库文件下载失败", e);
            throw new ServiceException("制品库文件下载失败");
        }

        return pluginName + "-" + versionNumber + ".zip";
    }

    @Override
    public int saveRatings(long id, MultiDimRatingSaveRequest request) {
        request.setType(RATING_TYPE_PLUGIN_ARTIFACT);
        request.setBusinessId(id);
        return ratingService.saveRating(request);
    }

    @Transactional(rollbackFor = Exception.class)
    @Lock4j(name = CustomerLockExecutor.PLUGIN_LOCK, keys = {"#id"}, acquireTimeout = 60000L)
    @Override
    public void install(long id, Long versionId) {
        PluginArtifact artifact = baseMapper.selectById(id);
        if (artifact == null) {
            throw new ServiceException("插件不存在");
        }

        if (artifact.getInstalledVersionId() != null) {
            throw new ServiceException("当前插件已安装，如需安装，请先卸载之前版本");
        }

        if (versionId == null) {
            versionId = artifact.getVersionId();
        }

        if (versionId == null) {
            throw new ServiceException("插件版本不存在");
        }

        Version version = versionService.getById(versionId);
        Long artifactFileId = version.getArtifactFileId();
        if (artifactFileId == null) {
            throw new ServiceException("插件制品不存在");
        }

        Map<String, String> types;
        try (InputStream artifactStream = minioFeignClient.downloadFile(artifactFileId)) {
            PluginManager manager = new PluginManager(new DefaultEngineManager(ewxDir, taskFeignClient));
            PluginManager.InstallResult result = manager.install(artifactStream, artifact.getPluginId());
            fileTrackerService.addAll(result.getInstalledFiles(), FILE_TRACKER_TYPE_PLUGIN, id);

            List<String> grammarFiles = result.getGrammarFiles();
            List<String> modelConfigFiles = result.getModelConfigFiles();
            String grammarFile = (grammarFiles != null && !grammarFiles.isEmpty()) ? grammarFiles.get(0) : null;
            String modelConfigFile = (modelConfigFiles != null && !modelConfigFiles.isEmpty()) ? modelConfigFiles.get(0) : null;

            ModelImportUtil.importNewModel("", grammarFile, modelConfigFile, null);

            PluginInfo pluginInfo = result.getPluginInfo();
            if (pluginInfo == null) return;

            types = pluginInfo.getTypes();
        } catch (IOException e) {
            log.error("插件导入失败", e);
            throw new ServiceException("插件导入失败");
        }

        List<ModelLibraryVo> libraries = modelLibraryService.listAll();
        if (types != null && !types.isEmpty()) {
            for (String type : types.keySet()) {
                String enginePath = types.get(type);
                createCategory(type, null, null, enginePath);
                for (ModelLibraryVo library : libraries) {
                    createCategory(type, library.getId(), library.getUniqueId(), enginePath);
                }
            }
        }

        artifact.setInstalledVersionId(versionId);
        baseMapper.updateById(artifact);
    }

    private void createCategory(String type, Long libraryId, String libraryUniqueId, String enginePath) {
        int lastDotIdx = StringUtils.lastIndexOf(enginePath, ".");
        if (lastDotIdx == -1) {
            return;
        }

        String categoryName = enginePath.substring(lastDotIdx + 1);
        String parentPath = StringUtils.substring(enginePath, 0, lastDotIdx);

        LambdaQueryWrapper<ModelCategoryForm> query = Wrappers.<ModelCategoryForm>lambdaQuery()
                .eq(ModelCategoryForm::getCategoryName, categoryName)
                .eq(ModelCategoryForm::getEnginePath, enginePath)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE);
        if (libraryId != null) {
            query.eq(ModelCategoryForm::getLibraryId, libraryId);
        } else {
            query.isNull(ModelCategoryForm::getLibraryId);
        }
        ModelCategoryForm one = modelCategoryFormService.getOne(query);
        if (one != null) {
            log.info("分类【{}】已存在", categoryName);
            return;
        }

        LambdaQueryWrapper<ModelCategoryForm> parentQuery = Wrappers.<ModelCategoryForm>lambdaQuery()
                .eq(ModelCategoryForm::getEnginePath, parentPath)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE);
        if (libraryId != null) {
            parentQuery.eq(ModelCategoryForm::getLibraryId, libraryId);
        } else {
            parentQuery.isNull(ModelCategoryForm::getLibraryId);
        }
        ModelCategoryForm parentCategory = modelCategoryFormService.getOne(parentQuery);
        if (parentCategory == null) {
            throw new ServiceException("父级分类【" + parentPath + "】不存在");
        }

        ModelCategoryForm categoryForm = new ModelCategoryForm();
        categoryForm.setDescrip("");
        categoryForm.setCategoryName(categoryName);
        categoryForm.setParentId(parentCategory.getCategoryId());
        categoryForm.setCurrentCategory(parentCategory.getCurrentCategory() + 1);
        categoryForm.setCurrentLevel(parentCategory.getCurrentLevel() + 1);
        categoryForm.setType(type);
        categoryForm.setEnginePath(enginePath);
        categoryForm.setShowPath(parentCategory.getShowPath() + "." + categoryName);
        categoryForm.setVisibility(CommonConstants.TRUE);
        if (libraryId != null) {
            categoryForm.setLibraryId(libraryId);
            categoryForm.setLibraryUniqueId(libraryUniqueId);
        }

        modelCategoryFormService.save(categoryForm);
    }

    @Lock4j(name = CustomerLockExecutor.PLUGIN_LOCK, keys = {"#id"}, acquireTimeout = 60000L)
    @Override
    public void uninstall(long id) {
        PluginArtifact artifact = baseMapper.selectById(id);
        if (artifact == null) {
            throw new ServiceException("插件不存在");
        }

        PluginManager manager = new PluginManager(new DefaultEngineManager(ewxDir, taskFeignClient));
        List<String> files = fileTrackerService.getAll(FILE_TRACKER_TYPE_PLUGIN, id);
        try {
            List<String> removedFiles = manager.uninstall(files);
            fileTrackerService.setFileDeleted(FILE_TRACKER_TYPE_PLUGIN, id, removedFiles);
        } catch (IOException e) {
            log.error("插件卸载失败", e);
            throw new ServiceException("插件卸载失败");
        }

        artifact.setInstalledVersionId(null);
        UpdateWrapper<PluginArtifact> wrapper = new UpdateWrapper<>();
        wrapper.eq("ID", id);
        wrapper.set("INSTALLED_VERSION_ID", null);
        update(wrapper);
    }

    @Override
    public void restartEngine() {
        PluginManager manager = new PluginManager(new DefaultEngineManager(ewxDir, taskFeignClient));
        manager.stopEngine();
        try {
            Thread.sleep(5000);
        } catch (Exception ignored) {
        }
        manager.startEngine();
    }

    @Override
    public PluginFilesGetResponse getPluginFiles() {
        Path pluginDir = Paths.get(ewxDir, "wsf_plugins");
        Collection<File> files = FileUtils.listFiles(pluginDir.toFile(), new String[]{"dll"}, true);

        PluginFilesGetResponse resp = new PluginFilesGetResponse();

        List<PluginFilesGetResponse.File> respFiles = new ArrayList<>();
        for (File file : files) {
            PluginFilesGetResponse.File f = new PluginFilesGetResponse.File();
            f.setName(FilenameUtils.getName(file.getName()));
            f.setDir(file.isDirectory());
            respFiles.add(f);
        }

        resp.setFiles(respFiles);

        return resp;
    }

}




