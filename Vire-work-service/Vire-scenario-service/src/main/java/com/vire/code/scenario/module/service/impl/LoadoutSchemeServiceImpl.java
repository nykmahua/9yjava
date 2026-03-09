package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.LineHandler;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.utils.IdUtil;
import com.vire.code.scenario.module.entity.convert.ILoadoutSchemeConvert;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeCreateRequest;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeModifyRequest;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeSwitchRequest;
import com.vire.code.scenario.module.entity.form.ModelFileContentModifyRequest;
import com.vire.code.scenario.module.entity.model.LoadoutScheme;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.ParaModuleJson;
import com.vire.code.scenario.module.entity.vo.LoadoutSchemeVo;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.mapper.LoadoutSchemeMapper;
import com.vire.code.scenario.module.mapper.ParaModuleJsonMapper;
import com.vire.code.scenario.module.mapper.ParaModuleMapper;
import com.vire.code.scenario.module.service.ILoadoutSchemeService;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.module.utils.ModelImportUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static com.vire.code.base.utils.MinioUtil.SCRIPT_ARCHIVE_BUCKET;
import static com.vire.code.scenario.module.service.impl.ParaModuleServiceImpl.MODEL_PARSE_PREFIX;

/**
 * <p>
 * 挂载方案服务实现类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-12-10 14:18:37
 */
@Slf4j
@Service
public class LoadoutSchemeServiceImpl extends ServiceImpl<LoadoutSchemeMapper, LoadoutScheme> implements ILoadoutSchemeService {

    @Autowired
    private ILoadoutSchemeConvert loadoutSchemeConvert;

    @Autowired
    private ParaModuleMapper paraModuleMapper;

    @Autowired
    private ParaModuleJsonMapper paraModuleJsonMapper;

    @Autowired
    private IModelLibraryService modelLibraryService;

    @Autowired
    private IParaModuleService paraModuleService;

    @Autowired
    private MinioFeignClient minioClient;

    @Autowired
    private XMinioClient xMinioClient;

    @Override
    public List<LoadoutSchemeVo> getList(long libraryId, Long platformTypeId) {
        LambdaQueryWrapper<LoadoutScheme> query = Wrappers.<LoadoutScheme>lambdaQuery();
        query.eq(LoadoutScheme::getLibraryId, libraryId)
                .eq(LoadoutScheme::getPlatformTypeId, platformTypeId);

        List<LoadoutScheme> loadoutSchemeList = baseMapper.selectList(query);
        List<LoadoutSchemeVo> loadoutSchemeVoList = loadoutSchemeList.stream()
                .map(e -> loadoutSchemeConvert.toVo(e))
                .collect(Collectors.toList());

        return loadoutSchemeVoList;
    }

    @Override
    public LoadoutSchemeVo getById(Long id) {
        LoadoutScheme loadoutScheme = baseMapper.selectById(id);
        if (loadoutScheme == null) {
            throw new ServiceException("挂载方案不存在");
        }

        LoadoutSchemeVo loadoutSchemeVo = loadoutSchemeConvert.toVo(loadoutScheme);
        return loadoutSchemeVo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(LoadoutSchemeCreateRequest request) {
        Long libraryId = request.getLibraryId();
        Long platformTypeId = request.getPlatformTypeId();

        requireUniqueName(null, request.getLibraryId(), request.getPlatformTypeId(), request.getName());

        // 更新当前方案的脚本(可能没有点击保存模型就直接创建方案了)
        updateOriginalScheme(platformTypeId, libraryId);

        LoadoutScheme loadoutScheme = loadoutSchemeConvert.toEntity(request);

        String scriptPath = getScriptPath(platformTypeId);
        String modelLibraryDir = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        Long scriptArchiveId = uploadScriptArchive(scriptPath, modelLibraryDir);
        loadoutScheme.setScriptArchiveId(scriptArchiveId);

        baseMapper.insert(loadoutScheme);
        Long id = loadoutScheme.getId();

        // 初始化为该模型最原始的挂载方案
        LoadoutScheme baseScheme = baseMapper.selectOne(Wrappers.<LoadoutScheme>lambdaQuery()
                .eq(LoadoutScheme::getPlatformTypeId, platformTypeId)
                .orderByAsc(LoadoutScheme::getId).last("limit 1"));
        if (baseScheme == null) {
            throw new ServiceException("初始化方案不存在");
        }
        importModel(id, libraryId, platformTypeId, baseScheme.getInitialArchiveId());

        // 切换到最新的方案
        ParaModule updateParaModule = new ParaModule();
        updateParaModule.setId(platformTypeId);
        updateParaModule.setLoadoutSchemeId(id);
        paraModuleMapper.updateById(updateParaModule);

        return id;
    }

    private void updateOriginalScheme(Long platformTypeId, Long libraryId) {
        ParaModule paraModule = getParaModule(platformTypeId);
        Long originalSchemeId = paraModule.getLoadoutSchemeId();

        LoadoutScheme originalScheme = baseMapper.selectById(originalSchemeId);
        Long scriptArchiveId = updateScriptArchive(originalScheme, libraryId, platformTypeId);
        originalScheme.setScriptArchiveId(scriptArchiveId);
        baseMapper.updateById(originalScheme);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createDefault(Long platformTypeId, String scriptPath, String modelLibraryDir, Long libraryId) {
        LoadoutScheme loadoutScheme = new LoadoutScheme();
        loadoutScheme.setName("基础方案");
        loadoutScheme.setPlatformTypeId(platformTypeId);
        loadoutScheme.setLibraryId(libraryId);

        try {
            Long scriptArchiveId = uploadScriptArchive(scriptPath, modelLibraryDir);
            loadoutScheme.setInitialArchiveId(scriptArchiveId);
            loadoutScheme.setScriptArchiveId(scriptArchiveId);
        } catch (Exception e) {
            ParaModule paraModule = getParaModule(platformTypeId);
            log.info("平台类型【{}】创建基础方案失败", paraModule.getModule(), e);
        }

        baseMapper.insert(loadoutScheme);
        return loadoutScheme.getId();
    }

    private Long uploadScriptArchive(String scriptPath, String modelLibraryDir) {
        List<String> dependencies = getDependencies(scriptPath, modelLibraryDir);

        ByteArrayOutputStream tmpOut = new ByteArrayOutputStream();
        archivePlatformTypeScripts(dependencies, modelLibraryDir, tmpOut);
        InputStream tmpIn = new ByteArrayInputStream(tmpOut.toByteArray());

        String name = IdUtil.uuid() + ".zip";
        MinioFileCommonVo uploadedFile = xMinioClient.upload(SCRIPT_ARCHIVE_BUCKET, name, (long) tmpOut.size(), "application/zip", tmpIn);

        return uploadedFile.getId();
    }

    private String getScriptPath(Long platformTypeId) {
        ParaModule paraModule = getParaModule(platformTypeId);
        ParaModuleJson paraModuleJson = getParaModuleJson(paraModule.getId());

        String detail = paraModuleJson.getDetail();
        if (detail == null) {
            return null;
        }

        String moduleSourceFile;
        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        try {
            JsonNode detailJson = mapper.readValue(detail, JsonNode.class);
            JsonNode module = detailJson.get("paraModule");
            if (module == null) {
                throw new ServiceException("未找到模型配置");
            }
            moduleSourceFile = module.get("sourceFile").asText();
        } catch (JsonProcessingException e) {
            log.error("模型配置解析失败", e);
            throw new ServiceException("模型配置解析失败");
        }

        return moduleSourceFile;
    }

    private List<String> getDependencies(String scriptPath, String modelLibraryDir) {
        String cacheDirStr = LocalCacheUtil.genModelCommonCacheRandomPath(MODEL_PARSE_PREFIX);
        File setupFile = Paths.get(cacheDirStr, "setup.txt").toAbsolutePath().toFile();
        try {
            FileUtils.writeStringToFile(setupFile, "include_once " + scriptPath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("文件写入错误", e);
            throw new ServiceException("文件写入错误");
        }

        List<String> paths = new ArrayList<>();
        String outputFile = Paths.get(cacheDirStr, "output.txt").toAbsolutePath().toString();
        try {
            ModelImportUtil.parseDependencies(modelLibraryDir, scriptPath, outputFile);
            FileUtil.readLines(new File(outputFile), StandardCharsets.UTF_8, (LineHandler) line -> {
                String tmp = modelLibraryDir.replace("\\", "/");
                if (line.startsWith(tmp)) {
                    paths.add(line.substring(tmp.length() + 1));
                }
            });
            return paths;
        } finally {
            try {
                FileUtil.del(outputFile);
            } catch (Exception ignore) {
            }
        }
    }

    private void archivePlatformTypeScripts(List<String> paths, String modelLibraryDir, OutputStream out) {
        try (ZipArchiveOutputStream zos = new ZipArchiveOutputStream(out)) {
            for (String path : paths) {
                ZipArchiveEntry entry = new ZipArchiveEntry(path);
                entry.setMethod(ZipArchiveEntry.DEFLATED);
                zos.putArchiveEntry(entry);
                Path scriptPath = Paths.get(modelLibraryDir, path);
                try (ReadableByteChannel in = Channels.newChannel(Files.newInputStream(scriptPath))) {
                    ByteBuffer buffer = ByteBuffer.allocate(1024 * 1024 * 8);
                    WritableByteChannel channel = Channels.newChannel(zos);
                    while (in.read(buffer) != -1) {
                        buffer.flip();
                        channel.write(buffer);
                        buffer.clear();
                    }
                }
                zos.closeArchiveEntry();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private ParaModule getParaModule(Long platformTypeId) {
        ParaModule paraModule = paraModuleMapper.selectOne(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getId, platformTypeId));
        if (paraModule == null) {
            throw new ServiceException("模型不存在");
        }
        return paraModule;
    }

    private ParaModuleJson getParaModuleJson(long paraModuleId) {
        ParaModuleJson paraModuleJson = paraModuleJsonMapper.selectOne(new LambdaQueryWrapper<ParaModuleJson>()
                .eq(ParaModuleJson::getIsDeleted, CommonConstants.FALSE)
                .eq(ParaModuleJson::getModuleId, paraModuleId));
        if (paraModuleJson == null) {
            throw new ServiceException("模型不存在");
        }
        return paraModuleJson;
    }

    @Override
    public void modify(Long id, LoadoutSchemeModifyRequest request) {
        LoadoutScheme originLoadoutScheme = baseMapper.selectById(id);
        if (originLoadoutScheme == null) {
            throw new ServiceException("方案不存在");
        }
        requireUniqueName(id, originLoadoutScheme.getLibraryId(), originLoadoutScheme.getPlatformTypeId(), request.getName());

        LoadoutScheme loadoutScheme = loadoutSchemeConvert.toEntity(request);
        loadoutScheme.setId(id);

        Long scriptArchiveId = updateScriptArchive(
                originLoadoutScheme,
                originLoadoutScheme.getLibraryId(),
                originLoadoutScheme.getPlatformTypeId()
        );
        loadoutScheme.setScriptArchiveId(scriptArchiveId);

        baseMapper.updateById(loadoutScheme);
    }

    public Long updateScriptArchive(LoadoutScheme originLoadoutScheme, long libraryId, Long platformTypeId) {
        String scriptPath = getScriptPath(platformTypeId);
        String modelLibraryDir = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        Long scriptArchiveId = uploadScriptArchive(scriptPath, modelLibraryDir);
        Long originScriptArchiveId = originLoadoutScheme.getScriptArchiveId();
        Long initialScriptArchiveId = originLoadoutScheme.getInitialArchiveId();
        if (originScriptArchiveId != null && !originScriptArchiveId.equals(initialScriptArchiveId)) {
            minioClient.delete(originScriptArchiveId);
        }

        return scriptArchiveId;
    }

    private void requireUniqueName(Long id, Long libraryId, Long platformTypeId, String name) {
        LambdaQueryWrapper<LoadoutScheme> query = Wrappers.<LoadoutScheme>lambdaQuery()
                .eq(LoadoutScheme::getName, name)
                .eq(LoadoutScheme::getPlatformTypeId, platformTypeId)
                .eq(LoadoutScheme::getLibraryId, libraryId);
        if (id != null) {
            query = query.ne(LoadoutScheme::getId, id);
        }
        Integer count = baseMapper.selectCount(query);
        if (count > 0) {
            throw new ServiceException("方案名称[" + name + "]重复");
        }
    }

    // TODO: 如果平台修改名称后，切换方案后会生成一个新的平台，待解决。
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void switchScheme(LoadoutSchemeSwitchRequest request) {
        long schemeId = request.getSchemeId();
        LoadoutScheme loadoutScheme = baseMapper.selectById(schemeId);
        if (loadoutScheme == null) {
            throw new ServiceException("挂载方案不存在");
        }
        Long libraryId = loadoutScheme.getLibraryId();
        Long platformTypeId = loadoutScheme.getPlatformTypeId();

        // 导入脚本
        importModel(schemeId, libraryId, platformTypeId, loadoutScheme.getScriptArchiveId());
    }

    private void importModel(Long schemeId, Long libraryId, Long platformTypeId, Long scriptArchiveId) {
        if (scriptArchiveId == null) {
            throw new ServiceException("脚本文件不存在");
        }
        String scriptPath = getScriptPath(platformTypeId);
        InputStream scriptArchiveInput = minioClient.downloadFile(scriptArchiveId);
        Map<String, String> scriptMap = unarchiveScript(scriptArchiveInput);
        String platformTypeScript = scriptMap.get(scriptPath);
        scriptMap.remove(scriptPath);

        try {
            paraModuleService.modifyFileContent(
                    ModelFileContentModifyRequest.builder()
                            .libraryId(libraryId)
                            .sourceFile(scriptPath)
                            .content(platformTypeScript)
                            .dependencies(scriptMap)
                            .build()
            );

            ParaModule updatedParaModule = new ParaModule();
            updatedParaModule.setId(platformTypeId);
            updatedParaModule.setLoadoutSchemeId(schemeId);
            paraModuleMapper.updateById(updatedParaModule);
        } catch (IOException e) {
            log.error("脚本修改失败", e);
            throw new ServiceException("脚本修改失败");
        }
    }

    private Map<String, String> unarchiveScript(InputStream input) {
        Map<String, String> scriptMap = new HashMap<>();
        try (ZipInputStream zInput = new ZipInputStream(input)) {
            ZipEntry entry;
            while ((entry = zInput.getNextEntry()) != null) {
                String name = entry.getName();
                if (!entry.isDirectory()) {
                    String script = IOUtils.toString(zInput, StandardCharsets.UTF_8);
                    scriptMap.put(name, script);
                }
                zInput.closeEntry();
            }
        } catch (IOException e) {
            log.error("解压文件失败", e);
            throw new ServiceException("解压文件失败");
        }
        return scriptMap;
    }

    @Override
    public void remove(Long id) {
        Integer count = paraModuleMapper.
                selectCount(
                        Wrappers.<ParaModule>lambdaQuery()
                                .eq(ParaModule::getLoadoutSchemeId, id)
                                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                );
        if (count > 0) {
            throw new ServiceException("当前挂载方案正在被使用");
        }
        baseMapper.deleteById(id);
    }

}
