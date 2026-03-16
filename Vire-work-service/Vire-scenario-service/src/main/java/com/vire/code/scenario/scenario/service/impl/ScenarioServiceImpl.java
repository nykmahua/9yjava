package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.*;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.file.FileSystemUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.text.csv.CsvWriter;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.lock.LockInfo;
import com.baomidou.lock.LockTemplate;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.common.InputStreamMultipartFile;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.base.entity.form.TaskResultNotifyForm;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.base.enums.FileTypeEnum;
import com.vire.code.base.enums.TaskStatusEnum;
import com.vire.code.base.enums.TaskTypeEnum;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.TaskFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.minio.XMinioClient;
import com.vire.code.base.utils.*;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.aspect.DownloadsCounter;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryManager;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryStatusEnum;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryTypeEnum;
import com.vire.code.scenario.common.entity.form.RatingSaveRequest;
import com.vire.code.scenario.common.entity.vo.AvgRatingsGetResp;
import com.vire.code.scenario.common.license.ActivationCodeUtil;
import com.vire.code.scenario.common.license.ScenarioCrypt;
import com.vire.code.scenario.common.license.SerialNumberUtil;
import com.vire.code.scenario.common.mapper.GlobalConfigMapper;
import com.vire.code.scenario.common.service.IDownloadsCounterService;
import com.vire.code.scenario.common.service.IRatingService;
import com.vire.code.scenario.common.service.IRecycleService;
import com.vire.code.scenario.config.CustomerLockExecutor;
import com.vire.code.scenario.config.ScenarioConfig;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ModelLibraryVersion;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.mapper.ModelLibraryMapper;
import com.vire.code.scenario.module.mapper.ModelLibraryVersionMapper;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.service.VcsService;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.module.utils.LocalCacheUtil;
import com.vire.code.scenario.module.utils.ZipUtil;
import com.vire.code.scenario.scenario.config.ScenarioModeConfig;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.convert.IScenarioConvert;
import com.vire.code.scenario.scenario.entity.convert.IScenarioCustomConvert;
import com.vire.code.scenario.scenario.entity.dto.SetMulitSampleParamDto;
import com.vire.code.scenario.scenario.entity.dto.TerrainDTO;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.*;
import com.vire.code.scenario.scenario.entity.vo.*;
import com.vire.code.scenario.scenario.mapper.MetricsInfoMapper;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.mapper.ScenarioMapper;
import com.vire.code.scenario.scenario.service.*;
import com.vire.code.scenario.scenario.service.provider.ExperimentDesignProvider;
import com.vire.code.scenario.scenario.service.provider.ExperimentSimpleSetProvider;
import com.vire.code.scenario.scenario.utils.*;
import com.vire.code.scenario.scenario.utils.EarthPositionCalculateUtil;
import com.vire.code.scenario.scenario.utils.StrUtils;
import com.vire.code.scenario.version.constant.VersionConstant;
import com.vire.code.scenario.version.entity.form.ScenarioVersionCreateRequest;
import com.vire.code.scenario.version.entity.vo.VersionVo;
import com.vire.code.scenario.version.service.VersionService;
import com.vire.code.utils.BaseUtils;
import com.vire.code.utils.SpringContextUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.FileSystem;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.vire.code.scenario.common.constant.Constant.DOWNLOADS_COUNTER_SCENARIO;
import static com.vire.code.scenario.common.constant.Constant.RATING_TYPE_SCENARIO;

/**
 * <p>
 * 仿真想定表 服务实现类
 * </p>
 *
 * @author vire
 * @date 2024-05-13 08:55:09
 */
@Slf4j
@Service
public class ScenarioServiceImpl extends ServiceImpl<ScenarioMapper, Scenario> implements IScenarioService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScenarioServiceImpl.class);

    @Autowired
    private ScenarioConfig scenarioConfig;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private IScenarioConvert scenarioConvert;

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    @Autowired
    private IScenarioCustomConvert scenarioCustomConvert;

    @Autowired
    private IRecentAccessScenarioService recentAccessScenarioService;

    @Autowired
    private IScenarioRecycleService scenarioRecycleService;

    @Autowired
    private IRecycleService recycleService;

    @Autowired
    private InnerUserFeign userFeign;

    @Autowired
    private MinioFeignClient minioFeignClient;

    @Autowired
    private IGroupService groupService;

    @Autowired
    private IModelLibraryService libraryService;

    @Autowired
    private ModelLibraryVersionMapper modelLibraryVersionMapper;

    @Autowired
    private ExperimentSimpleSetProvider simpleSetProvider;

    @Autowired
    private ExperimentDesignProvider designProvider;

    @Autowired
    private IExperimentFactorService factorService;

    @Autowired
    private IParaModuleService paraModuleService;

    @Autowired
    private ScenarioLibraryLinkMapper scenarioLibraryLinkMapper;

    private TtlListener<String> scenarioTtlListener;

    @Autowired
    private TaskFeignClient taskFeignClient;

    @Autowired
    private XMinioClient xMinioClient;

    @Autowired
    private LockTemplate lockTemplate;

    @Autowired
    private VcsService vcsService;
    @Autowired
    private MetricsInfoMapper metricsInfoMapper;
    @Autowired
    private ScenarioModeConfig scenarioModeConfig;
    @Autowired
    private NavigationJammerParameterService navigationJammerParameterService;

    @Value("${scenario.file.extra-exts}")
    private String[] extraExts;

    @Autowired
    private IDownloadsCounterService downloadsCounterService;

    @Autowired
    private IRatingService ratingService;

    @Autowired
    private VersionService versionService;

    @Autowired
    private ModelLibraryMapper modelLibraryMapper;

    @Autowired
    private IPlatformService iPlatformService;

    @Autowired
    private IDataCollectSchemeService dataCollectSchemeService;

    @Autowired
    private GlobalConfigMapper globalConfigMapper;

    @Value("${scenario.terrain}")
    private String terrain;

    /**
     * 监听器刷新间隔
     */
    public static final int LISTENER_PERIOD = 10;

    @Value("${init_script_dir:}")
    private String initScriptDir;

    @PostConstruct
    private void init() {
        int cacheTtl = scenarioConfig.getLocalCacheTtl();
        scenarioTtlListener = new TtlListener<>(cacheTtl, LISTENER_PERIOD, this::removeScenarioFromCacheForAllUser);
    }

    /**
     * 移除某个用户打开的想定记录
     *
     * @param scenarioEditId
     * @param userId
     */
    private void removeScenarioFromCache(String scenarioEditId, Long userId) {
        removeUserFromScenarioEditSession(scenarioEditId, Collections.singletonList(userId), false);
    }

    /**
     * 移除失效的打开想定缓存
     *
     * @param scenarioEditId
     */
    private void removeScenarioFromCacheForAllUser(String scenarioEditId) {
        List<Long> userIds = ScenarioCacheUtil.getUserId(scenarioEditId);
        removeUserFromScenarioEditSession(scenarioEditId, userIds, true);
    }

    private void removeUserFromScenarioEditSession(String scenarioEditId, List<Long> userIds, boolean removeAll) {
        ScenarioCacheUtil.OpenScenarioInfo info = ScenarioCacheUtil.getCacheInfo(scenarioEditId);
        if (info == null) {
            LOGGER.info("想定资源已经释放，scenarioEditId：{}", scenarioEditId);
            return;
        }

        if (removeAll) {
            info.reset();
        } else {
            for (Long userId : userIds) {
                info.removeUser(userId);
            }
        }
        notifyScenarioClosed(scenarioEditId, userIds);

        if (info.isNothing()) {
            LOGGER.info("释放加载的想定资源:{}", info);
            ScenarioNativeUtil.getInstance().RemoveScenario(info.getNativeId());
            ScenarioCacheUtil.clear(scenarioEditId);

            if (scenarioTtlListener != null) {
                scenarioTtlListener.remove(scenarioEditId);
            }
        }
    }

    private void notifyScenarioClosed(String scenarioEditId, List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        for (Long userId : userIds) {
            try {
                TaskResultNotifyForm notifyForm = new TaskResultNotifyForm();
                notifyForm.setTaskId(scenarioEditId + "-" + userId);
                notifyForm.setType(TaskTypeEnum.SCENARIO_EDIT.getCode());
                notifyForm.setStatus(TaskStatusEnum.SUCCESS.getCode());
                notifyForm.setUserId(userId);
                notifyForm.setScenarioName(ScenarioCacheUtil.getScenarioName(scenarioEditId));
                notifyForm.setStartupFileName(ScenarioCacheUtil.getStartUpCache(scenarioEditId));
                taskFeignClient.notify(notifyForm);
            } catch (Exception e) {
                LOGGER.error("想定编辑{}会话关闭通知发送失败", scenarioEditId, e);
            }
        }
    }

    @Override
    public boolean isOpen(Long scenarioId) {
        return ScenarioCacheUtil.isOpen(scenarioId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void heartBeat(String scenarioEditId) {
        // 获取不到缓存直接报错
        ScenarioCacheUtil.getNativeId(scenarioEditId);

        //心跳，用于保持想定不被移除
        scenarioTtlListener.refreshTtl(scenarioEditId);

        // 调用notify保证存活就行
        try {
            TaskResultNotifyForm taskResultNotifyForm = new TaskResultNotifyForm();
            taskResultNotifyForm.setTaskId(scenarioEditId + "-" + LoginUtil.currentUserId());
            taskResultNotifyForm.setType(TaskTypeEnum.SCENARIO_EDIT.getCode());
            taskResultNotifyForm.setStatus(TaskStatusEnum.RUNNING.getCode());
            taskResultNotifyForm.setUserId(LoginUtil.currentUserId());
            taskResultNotifyForm.setScenarioName(ScenarioCacheUtil.getScenarioName(scenarioEditId));
            taskResultNotifyForm.setStartupFileName(ScenarioCacheUtil.getStartUpCache(scenarioEditId));
            taskFeignClient.notify(taskResultNotifyForm);
        } catch (Exception e) {
            LOGGER.error("添加任务至任务管理异常", e);
        }
    }


    private void componentTreeFilter(List<ComponentTreeListVo.ComponentTreeVo> roots, String searchKey) {
        BaseTreeUtil.filterTreeList(roots, ComponentTreeListVo.ComponentTreeVo::getChildren,
                vo -> StringUtils.isEmpty(searchKey) || vo.getName().toLowerCase().contains(searchKey.toLowerCase()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ComponentTreeListVo componentList(String scenarioEditId, String searchKey) {
        String component = ScenarioNativeUtil.getInstance().GetGlobalComponent(ScenarioCacheUtil.getNativeId(scenarioEditId));
        ComponentTreeListVo vo = LibResultUtil.handleObject(component, ComponentTreeListVo.class);

        componentTreeFilter(vo.getSensor(), searchKey);
        componentTreeFilter(vo.getMover(), searchKey);
        componentTreeFilter(vo.getWeapon(), searchKey);
        componentTreeFilter(vo.getComm(), searchKey);
        componentTreeFilter(vo.getProcessor(), searchKey);

        return vo;
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public JsonNode componentDetail(String scenarioEditId, String componentType, String componentPath) {
        String res = ScenarioNativeUtil.getInstance().GetGlobalComponentData(ScenarioCacheUtil.getNativeId(scenarioEditId), componentType, componentPath);
        return LibResultUtil.handleObject(res, JsonNode.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void editGlobalComponent(EditGlobalComponentPara para) {
        for (EditGlobalComponentPara.Param param : para.getParams()) {
            String res = ScenarioNativeUtil.getInstance().EditGlobalComponent(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()),
                    para.getComponentName(), param.getParamName(), param.getValue());
            LibResultUtil.validate(res);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PlatformTypeDetailVo getPlatformTypeDetail(String scenarioEditId, String platType) {
        String res = ScenarioNativeUtil.getInstance().GetPlatformTypeWithComponent(ScenarioCacheUtil.getNativeId(scenarioEditId), platType);
        return LibResultUtil.handleObject(res, PlatformTypeDetailVo.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void editPlatTypeComponent(EditPlatTypeComponentPara para) {
        for (EditPlatTypeComponentPara.Param param : para.getParams()) {
            String res = ScenarioNativeUtil.getInstance().EditPlatTypeComponent(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), para.getPlatName(),
                    param.getComponentName(), param.getParamName(), param.getValue());
            LibResultUtil.validate(res);
        }
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateFile(String scenarioEditId, Map<String, String> txtData) {
        txtData.forEach((k, v) -> ScenarioNativeUtil.getInstance().EditFile(ScenarioCacheUtil.getNativeId(scenarioEditId), k, v));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void changeFile(String scenarioEditId, FileOptionPara para) {
        checkFileCanModify(para.getFileName(), scenarioEditId);
        checkFileCanModify(para.getNewFileName(), scenarioEditId);

        String res = ScenarioNativeUtil.getInstance().ChangeDirOrFile(ScenarioCacheUtil.getNativeId(scenarioEditId), para.getOption().ordinal(), para.getFileName(), para.getNewFileName());
        LibResultUtil.validate(res);
    }

    private void checkFileCanModify(String path, String scenarioEditId) {
        if (StringUtils.isEmpty(path)) {
            return;
        }
        Set<String> libraryNames = Arrays.stream(ScenarioCacheUtil.getAllLibraryDir(scenarioEditId))
                .map(File::getName)
                .collect(Collectors.toSet());
//        String s = path.split("/")[0];
        // 只对模型库根文件夹禁止操作
        boolean contains = libraryNames.contains(path);
        if (contains) {
            throw new ServiceException("禁止修改模型库：" + path);
        }
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public ScenarioVo saveScenario(ScenarioAddForm scenarioAddForm, Long userId) {
        Long groupId = getOrCreateDefaultGroup(scenarioAddForm.getGroupId());
        scenarioAddForm.setGroupId(groupId);

        Long scenarioId = saveScenario(scenarioAddForm, userId, true, true);
        Scenario scenario = getById(scenarioId);
        return BeanUtil.copyProperties(scenario, ScenarioVo.class);
    }

    private Long getOrCreateDefaultGroup(Long groupId) {
        if (groupId != null && groupId != -1) {
            return groupId;
        }

        Long userId = LoginUtil.currentUserId();
        LambdaQueryWrapper<Group> query = Wrappers.<Group>lambdaQuery()
                .eq(Group::getName, "我的项目")
                .eq(Group::getIsDelete, CommonConstants.FALSE)
                .eq(Group::getIsCase, Constants.IS_CASE_NO)
                .eq(Group::getCreateBy, userId);
        Group group = groupService.getOne(query);
        if (group != null) {
            return group.getId();
        }

        GroupAddForm groupAddForm = new GroupAddForm();
        groupAddForm.setName("我的项目");
        groupAddForm.setIsCase(Constants.IS_CASE_NO);

        return groupService.saveGroup(userId, groupAddForm);
    }

    private Long saveScenario(ScenarioAddForm scenarioAddForm, Long userId, boolean needCheckDuplicate, boolean needInit) {
        String scenarioName = scenarioAddForm.getScenarioName().trim();
        scenarioAddForm.setScenarioName(scenarioName);
        if (needCheckDuplicate) {
            checkDuplicate(scenarioAddForm);
        }
        Scenario scenario = scenarioConvert.addFormToEntity(scenarioAddForm);
        if (Objects.isNull(scenario.getUserId())) {
            scenario.setUserId(userId);
        }
        scenario.setScenarioFormat(scenarioAddForm.getFormat() != null ? scenarioAddForm.getFormat() : "txt");
        scenario.setCreatedBy(userId.toString());
        scenario.setUpdatedBy(userId.toString());
        this.save(scenario);
        // 添加至最近记录
        addRecentAccess(userId, scenario);

        if (CommonConstants.TRUE.equals(scenarioAddForm.getIsRemote())) {
            // 远程模型库的数据
            try {
                this.syncRemoteScenario(scenario.getId());
            } finally {
                endSyncing(scenario.getId());
            }
            return scenario.getId();
        }

        //生成想定文件
        File startUpFile = null;
        if (needInit) {
            startUpFile = initFiles(scenarioAddForm.getWithInitScripts());
        }
        //关联模型库
        if (CollectionUtil.isNotEmpty(scenarioAddForm.getLibraryLink())) {
            ArrayList<ScenarioLibraryLink> allLinkList = new ArrayList<>();
            for (ScenarioAddForm.LinkParam linkParam : scenarioAddForm.getLibraryLink()) {
                ModelLibrary newLibrary = libraryService.getById(linkParam.getLibraryId());
                if (newLibrary == null || Objects.equals(newLibrary.getIsDelete(), CommonConstants.TRUE)) {
                    throw new ServiceException("关联的模型库不存在");
                }
                //新增的
                ScenarioLibraryLink link = new ScenarioLibraryLink();
                link.setScenarioId(scenario.getId());
                link.setLibraryId(linkParam.getLibraryId());
                link.setLibraryVersionId(linkParam.getVersionId());
                link.setLibraryPath(newLibrary.getNameEn());
                //添加新增的记录
                scenarioLibraryLinkMapper.insert(link);
                allLinkList.add(link);
            }
            if (startUpFile != null) {
                File projectDir = startUpFile.getParentFile();
                updateLibraryLinkOnTxt(startUpFile, projectDir, allLinkList);
            }
        }

        //压缩文件并上传
        if (startUpFile != null) {
            File projectDir = startUpFile.getParentFile();
            Long fileId = MinioUtil.zipAndUploadScenarioIgnoreLib(projectDir, null);

            Scenario scenarioPara = new Scenario();
            scenarioPara.setId(scenario.getId());
            scenarioPara.setUsedStartTxt(startUpFile.getName());
            scenarioPara.setStartUpTxt(JSON.toJSONString(Collections.singletonList(startUpFile.getName())));
            scenarioPara.setFileId(fileId);

            updateById(scenarioPara);
        }

        return scenario.getId();
    }

    private File initFiles(Boolean withInitScripts) {
        String tmpDirPath = new File(FileUtil.getTmpDirPath(), UUID.fastUUID().toString(true)).getAbsolutePath();
        File projectDir = new File(tmpDirPath, "project");
        String startUpFileName = "startup.txt";
        File startUpFile = new File(projectDir.getAbsolutePath(), startUpFileName);
        LOGGER.info("创建启动文件");
        String fileContent = CommonUtil.readResourceFile("scenario/template/startup.tpl");

        // 写入初始想定附加脚本
        if (withInitScripts == null || withInitScripts) {
            try {
                fileContent = addExtraScripts(projectDir, fileContent);
            } catch (IOException e) {
                throw new ServiceException("新增额外脚本失败");
            }
        }

        //写入启动文件
        FileUtil.writeUtf8String(fileContent, startUpFile);
        return startUpFile;
    }

    private String addExtraScripts(File scenarioDir, String startupFile) throws IOException {
        File scenarioInitScriptDir = scenarioDir.toPath().resolve("init_scripts").toFile();
        FileUtils.forceMkdirParent(scenarioInitScriptDir);

        Path scriptDir = new File(this.initScriptDir).toPath();
        if (!scriptDir.toFile().exists()) {
            log.info("初始脚本目录 {} 不存在,已跳过", scriptDir.toAbsolutePath());
            return startupFile;
        }

        StringBuilder sb = new StringBuilder();
        Files.walkFileTree(scriptDir, new SimpleFileVisitor<Path>() {
            @Override
            public @NotNull FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                FileUtils.copyFileToDirectory(file.toFile(), scenarioInitScriptDir);
                String scriptPath = scriptDir.relativize(file).toString();
                scriptPath = scriptPath.replace("\\", "/");
                sb.append("include_once ").append("init_scripts/").append(scriptPath).append("\n");
                return FileVisitResult.CONTINUE;
            }
        });

        return sb + startupFile;
    }

    private String getModelLibraryInclude() {
        return "// 不要编辑此处内容（关联模型库自动生成）\ninclude_once " + Constants.SCENARIO_LINK_LIB_DIR_NAME;
    }

    private String getModelLibraryComment() {
        return "// 不要编辑此文件（关联模型库自动生成）";
    }

    private String getModelLibraryTpl(String libraryPath) {
        return CommonUtil.readResourceFile("scenario/template/model_library.tpl")
                .replace("${dirName}", libraryPath);
    }


    private void checkDuplicate(ScenarioAddForm scenarioAddForm) {
        // 校验想定名称, 判重逻辑: 同一类型(想定/案例), 同一分组下名称不能重复
        LambdaQueryChainWrapper<Scenario> queryChainWrapper = this.lambdaQuery()
                .eq(Scenario::getScenarioName, scenarioAddForm.getScenarioName())
                .eq(Scenario::getIsDelete, CommonConstants.FALSE)
                .eq(Scenario::getGroupId, scenarioAddForm.getGroupId());

        Integer count = queryChainWrapper.count();
        if (count > 0) {
            throw new ServiceException("想定名称重复！");
        }
    }

    /**
     * 添加想定至最近记录
     *
     * @param userId   用户id
     * @param scenario 想定id
     */
    private void addRecentAccess(Long userId, Scenario scenario) {
        RecentAccessAddReq recentAccessAddReq = new RecentAccessAddReq();
        recentAccessAddReq.setUserId(userId);
        recentAccessAddReq.setScenarioId(scenario.getId());
        recentAccessAddReq.setIsCase(scenario.getIsCase());
        recentAccessScenarioService.addAccess(recentAccessAddReq);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean edit(ScenarioEditForm editForm, Long userId) {
        Scenario scenarioOld = getById(editForm.getId());
        if (scenarioOld == null) {
            throw new ServiceException("编辑的想定不存在");
        }
        Scenario scenario = new Scenario();
        scenario.setId(editForm.getId());
        String authorName = editForm.getAuthorName();
        if (Objects.isNull(scenario.getUserId())) {
            scenario.setUserId(userId);
        }
        if (StringUtils.isNotBlank(authorName)) {
            scenario.setAuthor(authorName);
        }
        scenario.setUpdatedBy(userId.toString());
        long coverFileId = 0;
        //想定封面
        if (editForm.getCoverFile() != null) {
            MinioFileCommonVo uploadedCoverFile = xMinioClient.upload(Constants.SCENARIO_COVER_BUCKET, editForm.getCoverFile());
            scenario.setCoverUrl(uploadedCoverFile.getFullPath());
            coverFileId = uploadedCoverFile.getId();
        }
        //想定分组
        if (editForm.getGroupId() != null) {
            Group group = groupService.getById(editForm.getGroupId());
            if (group == null) {
                throw new ServiceException("切换的项目分组不存在");
            }
            if (Objects.equals(group.getIsDelete(), CommonConstants.TRUE)) {
                throw new ServiceException("项目分组已经删除");
            }
            if (!Objects.equals(group.getCreateBy(), userId)) {
                throw new ServiceException("修改的项目组不是属于自己的项目分组");
            }
            scenario.setGroupId(editForm.getGroupId());
        }
        //想定名称
        if (StringUtils.isNotEmpty(editForm.getScenarioName())) {
            long groupId = editForm.getGroupId() == null ? scenarioOld.getGroupId() : editForm.getGroupId();
            editCheckDuplicate(editForm.getScenarioName(), groupId, editForm.getId(),
                    scenarioOld.getIsCase(), userId);

            scenario.setScenarioName(editForm.getScenarioName());
        }
        //想定描述
        scenario.setDescribed(editForm.getDescribed());
        //想定标签
        if (StringUtils.isNotEmpty(editForm.getTags())) {
            modifyScenarioTags(scenario, editForm.getTags());
        }

        // 添加至最近记录
        addRecentAccess(userId, scenarioOld);

        modifyScenarioInZip(scenario, scenarioOld, coverFileId);

        return this.updateById(scenario);
    }

    private void modifyScenarioTags(Scenario scenario, String tagsString) {
        try {
            List<String> tags = JacksonUtil.readListValue(tagsString, String.class);
            tags.stream()
                    .collect(Collectors.groupingBy(e -> e))
                    .forEach((k, v) -> {
                        if (v.size() > 1) {
                            throw new ServiceException("标签重复：" + k);
                        }
                    });
            tags = tags.stream()
                    .map(String::trim)
                    .filter(StringUtils::isNotEmpty)
                    .peek(tag -> {
                        if (tag.length() > 100) {
                            throw new ServiceException("标签不能超过100个字符");
                        }
                    })
                    .collect(Collectors.toList());
            if (tags.size() > 50) {
                throw new ServiceException("标签不能超过50个");
            }
            scenario.setTags(JacksonUtil.toJsonStr(tags));
            String type = filterType(scenario.getTags());
            scenario.setScenarioFormat(type);

        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("标签格式异常");
        }
    }

    private void modifyScenarioInZip(Scenario updatedScenario, Scenario oldScenario, long coverFileId) {
        Long scenarioFileId = oldScenario.getFileId();
        InputStream originalZipFileIStream = xMinioClient.get(scenarioFileId);
        if (originalZipFileIStream == null) {
            throw new ServiceException("想定文件不存在");
        }

        Path dir = ZipUtil.unzipToTemp(originalZipFileIStream);
        List<XFileUtil.File> files = XFileUtil.listFiles(dir);

        String rstFilePath = null;
        for (XFileUtil.File file : files) {
            String path = file.getPath();
            if (path.endsWith(".rst")) {
                rstFilePath = path;
            }
        }

        if (files.size() < 2) {
            log.error("想定目录结构错误,文件id:{}", scenarioFileId);
            return;
        }

        XFileUtil.File projectFile = files.get(1);
        String projectName = dir.relativize(Paths.get(projectFile.getPath())).toString();
        ScenarioUtil.ScenarioInfo scenarioInfo = generateScenarioInfo(updatedScenario, oldScenario, rstFilePath, projectName, coverFileId);
        if (rstFilePath == null) {
            ScenarioUtil.createScenarioInfoFromTemplate(projectFile.getPath(), scenarioInfo);
        } else {
            ScenarioUtil.modifyScenarioInfo(rstFilePath, scenarioInfo);
        }

        // 更新文件
        ByteArrayOutputStream bOut = new ByteArrayOutputStream();
        try {
            ZipUtil.zipFile(dir.toFile(), bOut, true);
            byte[] zipData = bOut.toByteArray();
            InputStream input = new ByteArrayInputStream(bOut.toByteArray());

            MultipartFile multipartFile = new InputStreamMultipartFile("file", input, "", zipData.length);
            minioFeignClient.updateFile(scenarioFileId, multipartFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private ScenarioUtil.ScenarioInfo generateScenarioInfo(Scenario updatedScenario, Scenario oldScenario,
                                                           String rstFilePath, String projectName, long coverFileId) {
        Long groupId = updatedScenario.getGroupId();
        if (rstFilePath == null && groupId == null) {
            groupId = oldScenario.getGroupId();
        }
        String groupName = null;
        if (groupId != null) {
            Group group = groupService.getById(groupId);
            if (group == null) {
                throw new ServiceException("分组不存在");
            }
            groupName = group.getName();
        }

        String coverUrl = updatedScenario.getCoverUrl();
        if (rstFilePath == null && coverUrl == null) {
            coverUrl = oldScenario.getCoverUrl();
        }
        byte[] coverData = null;
        if (coverUrl != null) {
            try (InputStream coverInput = xMinioClient.get(coverFileId)) {
                coverData = IOUtils.toByteArray(coverInput);
            } catch (IOException e) {
                log.info("封面下载失败,文件id:{}", coverFileId);
            }
        }

        String startUpTxt = updatedScenario.getUsedStartTxt();
        if (rstFilePath == null && startUpTxt == null) {
            startUpTxt = oldScenario.getUsedStartTxt();
        }

        String described = updatedScenario.getDescribed();
        if (rstFilePath == null && described == null) {
            described = oldScenario.getDescribed();
        }

        String title = updatedScenario.getScenarioName();
        if (rstFilePath == null && title == null) {
            title = oldScenario.getScenarioName();
        }

        List<String> tags = null;
        String tagsJson = updatedScenario.getTags();
        if (rstFilePath == null && tagsJson == null) {
            tagsJson = oldScenario.getTags();
        }
        if (tagsJson != null) {
            tags = JacksonUtil.readListValue(tagsJson, String.class);
        }

        ScenarioUtil.ScenarioInfo scenarioInfo = new ScenarioUtil.ScenarioInfo();
        scenarioInfo.setName(projectName);
        scenarioInfo.setGroup(groupName);
        scenarioInfo.setTags(StringUtils.join(tags, ","));
        scenarioInfo.setStartup(startUpTxt);
        scenarioInfo.setTitle(title);
        scenarioInfo.setSummary(described);
        scenarioInfo.setCover(coverData);

        return scenarioInfo;
    }

    private void editCheckDuplicate(String scenarioName, long groupId, long scenarioId, int isCase, Long userId) {
        // 校验想定名称, 判重逻辑: 同一类型(想定/案例), 同一分组下名称不能重复
        LambdaQueryChainWrapper<Scenario> queryChainWrapper = this.lambdaQuery()
                .eq(Scenario::getIsDelete, CommonConstants.FALSE)
                .eq(Scenario::getScenarioName, scenarioName)
                .eq(Scenario::getIsCase, isCase)
                .eq(Scenario::getGroupId, groupId)
                .ne(Scenario::getId, scenarioId);

        // 想定判重时增加用户条件
        if (Objects.equals(isCase, Constants.IS_CASE_NO)) {
            queryChainWrapper.eq(Scenario::getUserId, userId);
        }
        Scenario oldScenario = queryChainWrapper.one();
        if (BaseUtils.isNotEmpty(oldScenario)) {
            throw new ServiceException("想定名称重复！");
        }
    }

    /**
     * 删除一批次想定或案列数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteByIds(List<Long> ids, Long userId, boolean force) {
        // 改造为逻辑删除
        if (CollectionUtil.isEmpty(ids)) {
            return false;
        }

        //检查是否在占用
        if (!force) {
            for (Long id : ids) {
                //检查想定是否正在编辑
                if (isOpen(id)) {
                    Scenario scenario = getById(id);
                    if (scenario == null) {
                        throw new ServiceException("需要删除的想定不存在");
                    }
                    throw new ServiceException("想定(" + scenario.getScenarioName() + ")正在编辑，不能删除");
                }
            }
        }

        Long randomId = ids.get(0);
        Scenario randomScenario = getById(randomId);
        Integer isCase = randomScenario.getIsCase();
        int type;
        if (Constants.IS_CASE_YES.equals(isCase)) {
            type = RecycleEnum.CASE.getCode();
        } else {
            type = RecycleEnum.SCENARIO.getCode();
        }

        List<Scenario> updateEntities = new ArrayList<>();
        ids.forEach(id -> {
            Scenario update = new Scenario();
            update.setId(id);
            update.setIsDelete(CommonConstants.TRUE);
            updateEntities.add(update);
        });

        // 逻辑删除
        boolean result = updateBatchById(updateEntities);

        // 删除想定场景的最近记录
        recentAccessScenarioService.deleteScenarioAccess(userId, ids);

        // 根据想定和网格类型删除配置信息
        globalConfigMapper.delGlobalConfigByGrid(ids, "ZONE_GRID");

        // 添加进回收站
        List<RecycleAddForm> forms = ids.stream().map(id -> {
            RecycleAddForm form = new RecycleAddForm();
            form.setSourceId(id);
            form.setType(type);
            return form;
        }).collect(Collectors.toList());
        recycleService.addBatch(forms);

        return result;
    }

    @SuppressWarnings({"unchecked"})
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Page<ScenarioListInfoVo> listInGroup(ScenarioSearchInGroupForm req) {
        Long groupId = req.getGroupId();
        String keyword = null;
        if (StringUtils.isNoneBlank(req.getKeyword())) {
            keyword = "%" + req.getKeyword().trim().toLowerCase() + "%";
        }
        //按标签过滤
        String tagJson = null;
        if (StringUtils.isNotEmpty(req.getTag())) {
            tagJson = JacksonUtil.toJsonStr(Collections.singletonList(req.getTag()));
        }

        String startTime = null;
        String endTime = null;
        if (!StringUtils.isEmpty(req.getDate())) {
            startTime = req.getDate() + " 00:00:00";
            endTime = req.getDate() + " 23:59:59";
        }
        List<Scenario> scenarioList = baseMapper.listInGroup(groupId, keyword, tagJson,
                startTime, endTime, req.isCase(), LoginUtil.currentUserId(), req.getOrderBy(), req.isAsc());

        //标签二次过滤
        if (StringUtils.isNotEmpty(req.getKeyword())) {
            scenarioList = scenarioList.stream()
                    .filter(e -> {
                        if (StringUtils.isEmpty(e.getTags())) {
                            return false;
                        }
                        if (e.getScenarioName().toLowerCase().contains(req.getKeyword().toLowerCase())) {
                            return true;
                        }

                        if (e.getSerialNumber().toLowerCase().contains(req.getKeyword().toLowerCase())) {
                            return true;
                        }

                        return JacksonUtil.readListValue(e.getTags(), String.class)
                                .stream()
                                .anyMatch(s -> s.toLowerCase().contains(req.getKeyword().toLowerCase()));
                    })
                    .collect(Collectors.toList());
        }
        Page<ScenarioListInfoVo> page = req.page();
        page.setTotal(scenarioList.size());
        page.setPages(scenarioList.size() / page.getSize() + 1);
        if (CollectionUtil.isEmpty(scenarioList)) {
            return page;
        }
        //数据分页
        scenarioList = scenarioList.subList((int) (page.getCurrent() * page.getSize() - page.getSize()),
                (int) Math.min(page.getCurrent() * page.getSize(), scenarioList.size()));

        scenarioList.forEach(a -> {
            String status = a.getStatus();
            if (SyncRemoteRepositoryStatusEnum.SYNCING.name().equals(status)) {
                if (DateUtil.parse(a.getSyncTime(), "yyyy-MM-dd HH:mm:ss").between(new Date(), DateUnit.SECOND) > 50 * 60) {
                    a.setStatus(SyncRemoteRepositoryStatusEnum.INIT.name());
                }
            }
        });

        List<ScenarioListInfoVo> data = scenarioCustomConvert.toList(scenarioList);
        // 获取组装数据
        List<Long> userIds = scenarioList.stream()
                .map(Scenario::getUserId)
                .filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, String> userInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(userIds)) {
            try {
                Result<Map<Long, String>> userInfoMapTmp = userFeign.userNameMap(userIds);
                userInfoMap.putAll(userInfoMapTmp.getData());
            } catch (Exception e) {
                log.error("获取用户信息失败", e);
            }
        }
        List<Long> groupIds = scenarioList.stream()
                .map(Scenario::getGroupId)
                .filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, String> groupInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(groupIds)) {
            groupInfoMap.putAll(groupService.listByIds(groupIds)
                    .stream().collect(Collectors.toMap(Group::getId, Group::getName)));
        }

        List<Long> versionIds = data.stream().map(ScenarioListInfoVo::getVersionId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> scenarioIds = data.stream().map(ScenarioListInfoVo::getId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());

        Map<Long, Integer> downloadsMap = getDownloads(scenarioIds);
        Map<Long, AvgRatingsGetResp.Rating> ratingsMap = getRatings(scenarioIds);
        Map<Long, VersionVo> versionMap = getVersions(versionIds);

        String proxyUrl = minioFeignClient.getProxyUrl("/").getData();

        data.forEach(inner -> {
            Long authorId = inner.getAuthorId();
            String authorName = inner.getAuthorName();

            inner.setGroupName(groupInfoMap.get(groupId));
            if (StringUtils.isBlank(authorName)) {
                inner.setAuthorName(userInfoMap.get(authorId));
            }
            if (StringUtils.isNotBlank(inner.getCoverUrl())) {
                inner.setCoverUrl(proxyUrl + inner.getCoverUrl());
            }

            Integer downloads = downloadsMap.get(inner.getId());
            inner.setDownloads(downloads == null ? 0 : downloads);

            AvgRatingsGetResp.Rating rating = ratingsMap.get(inner.getId());
            inner.setRatings(rating == null ? 0 : rating.getRating());
            inner.setRatingsUserCount(rating == null ? 0 : rating.getRatingsUserCount());
            inner.setVersion(inner.getVersionId() == null ? null : versionMap.get(inner.getVersionId()));

            String serialNumber = inner.getSerialNumber();
            String code = inner.getActivationCode();
            if (StringUtils.isNotBlank(serialNumber)) {
                inner.setActivated(StringUtils.isNotBlank(code));
            } else {
                inner.setActivated(true);
            }
        });

        page.setRecords(data);
        return page;
    }

    private Map<Long, Integer> getDownloads(List<Long> scenarioIds) {
        return downloadsCounterService.getDownloads(DOWNLOADS_COUNTER_SCENARIO, scenarioIds);
    }

    private Map<Long, AvgRatingsGetResp.Rating> getRatings(List<Long> scenarioIds) {
        AvgRatingsGetResp ratings = ratingService.getAvgRatings(RATING_TYPE_SCENARIO, scenarioIds);
        return ratings == null ? new HashMap<>() : ratings.getAvgRatings();
    }

    private Map<Long, VersionVo> getVersions(List<Long> versionIds) {
        Map<Long, VersionVo> versionMap = versionService.getVersions(versionIds, VersionConstant.TYPE_SCENARIO);
        return versionMap == null ? new HashMap<>() : versionMap;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ScenarioVo addByFile(Long groupId, String scenarioName, MultipartFile file, Integer isCase) throws IOException {
        return addByFile(groupId, scenarioName, file, isCase, "txt");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ScenarioVo addByFile(Long groupId, String scenarioName, MultipartFile file, Integer isCase, String type) throws IOException {
        groupId = getOrCreateDefaultGroup(groupId);

        Long userId = LoginUtil.currentUserId();
        if (StringUtils.isEmpty(file.getOriginalFilename())) {
            throw new ServiceException("上传的文件名不能为空");
        }
        boolean isZipFile = file.getOriginalFilename().endsWith(".zip");
        if (!isZipFile) {
            throw new ServiceException("上传的文件必须是zip格式");
        }
        LambdaQueryWrapper<Group> groupQuery = new LambdaQueryWrapper<Group>().eq(Group::getIsDelete, CommonConstants.FALSE)
                .eq(Group::getId, groupId);
        if (groupService.count(groupQuery) <= 0) {
            throw new ServiceException("项目不存在");
        }

        org.springframework.util.StopWatch stopWatch = new org.springframework.util.StopWatch();
        stopWatch.start();

        Path tmpPath = CommonUtil.getTmpPath("scenario", UUID.fastUUID().toString(true), file.getOriginalFilename());
        Files.createDirectories(tmpPath.getParent());
        file.transferTo(tmpPath);

        stopWatch.stop();
        log.info("保存想定临时文件耗时: {} ms", stopWatch.getTotalTimeMillis());

        // 转换后再说
        Path targetPath = ScenarioFormatTransferUtil.importTo(tmpPath, type);
        if (targetPath != tmpPath) {
            try {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(tmpPath);
            } catch (Exception ignore) {

            }
        }
        tmpPath = targetPath;

        try {
            //rst描述文件信息
            List<Map<String, Object>> rstInfoMapList = new ArrayList<>();
            //启动文件信息
            Map<String, String> startUpTxt = new HashMap<>();
            //读取压缩包信息
            Long scenarioUniqueId = ScenarioUtil.readScenarioZip(tmpPath.toFile(), rstInfoMapList, startUpTxt);
            Set<String> startUpTxtFileNameSet = startUpTxt.keySet();
            if (startUpTxtFileNameSet.isEmpty()) {
                throw new ServiceException("解析不到启动文件");
            }

            Map<String, Object> scenarioInfo;

            LOGGER.info("解析的rst文件信息:{}", rstInfoMapList);
            scenarioInfo = rstInfoMapList.stream().filter(m -> StringUtils.isNotEmpty((CharSequence) m.get("title"))).findFirst().orElseGet(() -> {
                Map<String, Object> map = new HashMap<>();
                LOGGER.info("没有找到rst文件，默认为上传文件名：{}", file.getOriginalFilename());
                //设置默认值
                String title;
                String originalFilename = file.getOriginalFilename();
                title = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
                map.put("title", title);
                LOGGER.info("生成默认值：{}", map);
                return map;
            });

            ScenarioAddForm addForm = new ScenarioAddForm();
            // 想定名称
            scenarioName = StringUtils.isNotEmpty(scenarioName) ? scenarioName : (String) scenarioInfo.get("title");
            LOGGER.info("导入想定，名称：{}", scenarioName);
            addForm.setScenarioName(scenarioName);
            if (scenarioUniqueId != null) {
                addForm.setSerialNumber(SerialNumberUtil.getSerialNumber(scenarioUniqueId));
            }

            // 判断想定/案例名称是否重复
            LambdaQueryChainWrapper<Scenario> queryChainWrapper = lambdaQuery()
                    .eq(Scenario::getScenarioName, scenarioName)
                    .eq(Scenario::getGroupId, groupId)
                    .eq(Scenario::getIsDelete, CommonConstants.FALSE)
                    .eq(Scenario::getIsCase, isCase);
            if (Objects.equals(isCase, Constants.IS_CASE_NO)) {
                // 是想定, 增加用户识别
                queryChainWrapper.eq(Scenario::getUserId, userId);
            }
            Integer count = queryChainWrapper.count();
            if (count > 0) {
                throw new ServiceException("想定名称【" + scenarioName + "】不可重复");
            }
            boolean needCheckDuplicate = false;

            stopWatch.start();
            //上传minio获得文件id
            MinioFileCommonVo uploadedFile = xMinioClient.upload(Constants.SCENARIO_FILE_BUCKET, tmpPath.toFile());
            long fileId = uploadedFile.getId();
            stopWatch.stop();
            log.info("持久化想定文件耗时: {} ms", stopWatch.getTotalTimeMillis());

            // 想定封面
            String coverName = (String) scenarioInfo.get(ScenarioUtil.COVER_NAME);
            byte[] coverBytes = (byte[]) scenarioInfo.get(ScenarioUtil.COVER_BYTES);
            String fullPath = null;
            if (coverBytes != null) {
                LOGGER.info("上传封面：{}", coverName);
                InputStreamMultipartFile coverFile = new InputStreamMultipartFile("file",
                        new ByteArrayInputStream(coverBytes), coverName, coverBytes.length);
                //上传封面，获取封面地址
                MinioFileCommonVo uploadedCoverFile = xMinioClient.upload(Constants.SCENARIO_COVER_BUCKET, coverFile);
                fullPath = uploadedCoverFile.getFullPath();
            }

            addForm.setFileId(fileId);
            addForm.setGroupId(groupId);

            //按字母排序
            List<String> list = new ArrayList<>(startUpTxtFileNameSet);
            list.sort(String::compareTo);
            String startUp = JSON.toJSONString(list);
            addForm.setStartUpTxt(startUp);
            String defaultStartup = (String) scenarioInfo.get("startup");
            if (StringUtils.isEmpty(defaultStartup) || !list.contains(defaultStartup)) {
                //优先选择含有end_time的文件,其次使用第一个txt文件
                defaultStartup = list.stream()
                        .filter(name -> startUpTxt.get(name).contains("end_time"))
                        .findFirst()
                        .orElseGet(() -> list.get(0));
            }
            addForm.setUsedStartTxt(defaultStartup);

            //移除所有不需要的元素
            Iterator<Map.Entry<String, Object>> iterator = scenarioInfo.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, Object> entry = iterator.next();
                String key = entry.getKey();
                if (key.startsWith("__") && key.endsWith("__")) {
                    iterator.remove();
                }
            }

            String summary = (String) scenarioInfo.get("summary");
            addForm.setDescribed(summary);
            addForm.setCoverUrl(fullPath);
            addForm.setIsCase(isCase);

            //添加rst标签
            String tags = scenarioInfo.getOrDefault("tags", "").toString();
            ArrayList<String> tagList = new ArrayList<>();
            if (!tags.equals("n/a")) {
                //使用多种分隔符进行分隔
                List<String> collect = Arrays.stream(tags.split(Constants.SCENARIO_RST_TAG_SPLIT))
                        .filter(StringUtils::isNotBlank)
                        .collect(Collectors.toList());
                tagList.addAll(collect);
            }
//            if (!StringUtils.isEmpty(type)) {
//                tagList.add(type);
//            }
            addForm.setTags(JacksonUtil.toJsonStr(tagList));
            addForm.setFormat(type);
            // 不再次检查名称是否重复
            long scenarioId = saveScenario(addForm, userId, needCheckDuplicate, false);

            // 关联版本
            long versionId = createVersion(scenarioId);
            Scenario scenarioPara = new Scenario();
            scenarioPara.setId(scenarioId);
            scenarioPara.setVersionId(versionId);
            baseMapper.updateById(scenarioPara);

            Scenario scenario = getById(scenarioId);
            ScenarioVo scenarioVo = BeanUtil.copyProperties(scenario, ScenarioVo.class);

            Result<String> proxyUrl = minioFeignClient.getProxyUrl(fullPath);
            if (proxyUrl.isSuccess() && StringUtils.isNotBlank(scenarioVo.getCoverUrl())) {
                scenarioVo.setCoverUrl(proxyUrl.getData());
            }
            return scenarioVo;
        } finally {
            FileUtil.del(tmpPath);
        }
    }

    private long createVersion(long scenarioId) {
        ScenarioVersionCreateRequest request = new ScenarioVersionCreateRequest();
        request.setVersionNumber("1.0.0");
        request.setChangelog("初始化版本");
        return versionService.createScenarioVersion(scenarioId, request);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ScenarioVo info(Long scenarioId) {
        Scenario scenario = getById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }
        ScenarioVo scenarioVo = scenarioConvert.sourceToTarget(scenario);

        String proxyUrl = minioFeignClient.getProxyUrl("/").getData();
        String coverUrl = scenarioVo.getCoverUrl();
        if (com.vire.code.utils.StringUtils.isNotBlank(coverUrl)) {
            scenarioVo.setCoverUrl(proxyUrl + coverUrl);
        }

        String startupFile = ScenarioCacheUtil.getStartupFile();
        if (Objects.nonNull(startupFile)) {
            scenarioVo.setUsedStartTxt(startupFile);
        }

        String author = scenario.getAuthor();
        if (StringUtils.isBlank(author)) {
            Map<Long, String> userNameMap = ResultHandleUtil.handle(() ->
                    userFeign.userNameMap(Collections.singletonList(scenario.getUserId())), "获取用户名失败");
            scenarioVo.setAuthorName(userNameMap.get(scenario.getUserId()));
        } else {
            scenarioVo.setAuthorName(author);
        }

        List<VersionVo> scenarioVersions = versionService.getVersions(scenarioId, DOWNLOADS_COUNTER_SCENARIO, scenario.getVersionId());
        scenarioVo.setVersions(scenarioVersions);

        int downloads = downloadsCounterService.getDownloads(DOWNLOADS_COUNTER_SCENARIO, scenarioId);
        scenarioVo.setDownloads(downloads);

        AvgRatingsGetResp.Rating rating = ratingService.getAvgRatings(RATING_TYPE_SCENARIO, scenarioId);
        if (rating != null) {
            scenarioVo.setRatings(rating.getRating());
            scenarioVo.setRatingsUserCount(rating.getRatingsUserCount());
        }

        String serialNumber = scenario.getSerialNumber();
        String code = scenario.getActivationCode();
        if (StringUtils.isNotBlank(serialNumber)) {
            scenarioVo.setActivated(StringUtils.isNotBlank(code));
        } else {
            scenarioVo.setActivated(true);
        }

        List<ScenarioLibraryLink> libraryLinks = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        List<ScenarioLibraryLinkVo> linkVoList = BeanUtil.copyToList(libraryLinks, ScenarioLibraryLinkVo.class);
        scenarioVo.setLinkLibraryList(linkVoList);

        return scenarioVo;
    }

    @Override
    public List<String> startUpTxtList(Long scenarioId) {
        Scenario scenario = lambdaQuery().select(Scenario::getStartUpTxt)
                .eq(Scenario::getId, scenarioId)
                .one();
        if (scenario == null) {
            return new ArrayList<>();
        }
        String startUpTxt = scenario.getStartUpTxt();
        return JSON.parseArray(startUpTxt, String.class);
    }

    @Override
    public List<FileTreeVo> readAllTxt(String scenarioEditId, String searchKey) {
        String res = ScenarioNativeUtil.getInstance().GetDirTreeStruct(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<FileTreeVo> treeVoList = LibResultUtil.handleList(res, FileTreeVo.class);
        Map<String, FileTreeVo> map = CommonUtil.toMap(treeVoList, FileTreeVo::getPath);
        Set<String> libraryNames = Arrays.stream(ScenarioCacheUtil.getAllLibraryDir(scenarioEditId))
                .map(File::getName)
                .collect(Collectors.toSet());

        String rootDir = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);
        Path rootDirPath = Paths.get(rootDir);
        if (!rootDirPath.toFile().exists()) {
            throw new ServiceException("文件目录不存在");
        }

        for (FileTreeVo treeVo : treeVoList) {
            String path = treeVo.getPath();
            String[] split = path.split("/");
            // 模型库的根级文件夹不允许操作
            boolean contains = libraryNames.contains(path);

            File scriptFile = rootDirPath.resolve(path).toFile();
            if (!scriptFile.exists()) {
                continue;
            }

            boolean editable;
            if (scriptFile.isDirectory()) {
                editable = true;
            } else {
                editable = StringUtils.endsWith(path, ".txt") || StringUtils.endsWithAny(path, extraExts);
            }

            treeVo.setCanModify(!contains && editable);
            putFileInParent(map, Arrays.asList(split), treeVo);
        }
        for (FileTreeVo vo : map.values()) {
            List<FileTreeVo> children = vo.getChildren();
            sortFileVoList(children);
        }
        List<FileTreeVo> roots = map.values().stream()
                .filter(e -> e.getParent() == null)
                .collect(Collectors.toList());
        // 过滤
        BaseTreeUtil.filterTreeNodeList(roots, FileTreeVo::getChildren, vo -> !vo.getName().startsWith("."));
        BaseTreeUtil.filterTreeList(roots, FileTreeVo::getChildren,
                vo -> StringUtils.isEmpty(searchKey) || vo.getName().toLowerCase().contains(searchKey.toLowerCase()),
                true);
        sortFileVoList(roots);
        return roots;
    }

    private void sortFileVoList(List<FileTreeVo> list) {
        list.sort((a, b) -> a.getIsDir() == b.getIsDir()
                ? a.getName().compareTo(b.getName())
                : (a.getIsDir() ? -1 : 1));
    }


    private void putFileInParent(Map<String, FileTreeVo> map, List<String> dirList, FileTreeVo treeVo) {
        List<String> parentList = new ArrayList<>();
        if (!dirList.isEmpty()) {
            parentList = dirList.subList(0, dirList.size() - 1);
        }
        String parentPath = String.join("/", parentList);
        FileTreeVo parent = map.get(parentPath);
        if (parent == null && !parentList.isEmpty()) {
            parent = new FileTreeVo();
            String name = parentList.get(parentList.size() - 1);
            parent.setName(name);
            parent.setPath(parentPath);
            map.put(parent.getPath(), parent);
            putFileInParent(map, parentList, parent);
        }
        if (parent == null) {
            return;
        }
        treeVo.setParent(parent);
        map.put(treeVo.getPath(), treeVo);
        parent.getChildren().add(treeVo);
    }

    @Override
    public String getFileContent(String scenarioEditId, String path) {
        String localDir = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);
        if (StringUtils.isEmpty(localDir)) {
            throw new ServiceException("路径错误");
        }

        File file = Paths.get(localDir).resolve(path).toFile();
        if (!file.exists()) {
            throw new ServiceException("文件不存在");
        }
        if (file.isDirectory()) {
            throw new ServiceException("文件为目录");
        }

        try {
            return FileUtils.readFileToString(file, "UTF-8");
        } catch (IOException e) {
            log.error("文件读取异常: {}", file.getAbsoluteFile(), e);
            throw new ServiceException("文件读取异常");
        }
    }

    /**
     * 加载并缓存信息
     *
     * @param libraryPaths 模型库路径，重新加载已经有缓存时，可以传null
     */
    public void openLocalScenario(String scenarioEditId, Long scenarioId, String startUpFile, String localPath, List<String> libraryPaths) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        String startFileFullPath = Paths.get(localPath, startUpFile).toString();
        if (!new File(startFileFullPath).exists()) {
            throw new ServiceException("启动文件不存在");
        }
        Scenario scenario = getById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }
        Long userId = LoginUtil.currentUserId();
        LOGGER.info("打开想定参数：{}, {}, {},{},{}", scenarioEditId, userId, scenarioId, scenario.getScenarioName(), startFileFullPath);
        if (libraryPaths == null) {
            // 已经打开想定的场景，存在缓存
            libraryPaths = ScenarioCacheUtil.getCacheInfo(scenarioEditId).getLibraryPaths();
        }

        // 重新加入缓存
        ScenarioCacheUtil.putInfoCache(scenarioEditId, scenarioId, scenario.getScenarioName(), localPath, startUpFile, libraryPaths, userId);
        try {
            int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
            try {
                ScenarioNativeUtil.getInstance().RemoveScenario(nativeId);
            } catch (Throwable ignored) {
            }
            String res = ScenarioNativeUtil.getInstance().SetWorkPath(nativeId, scenario.getScenarioName(), startFileFullPath);
            LibResultUtil.validate(res);
        } catch (Exception e) {
            // 将打开缓存失败，则清掉内存中的缓存
            ScenarioCacheUtil.clear(scenarioEditId);
            throw e;
        }

        //添加想定到生命周期管理，管理打开的想定
        scenarioTtlListener.add(scenarioEditId);

        stopWatch.stop();
        LOGGER.info("加载想定耗时: {} ms", stopWatch.getTotalTimeMillis());
    }


    @Override
    public String curStartUpTxt(Long scenarioId) {
        Scenario scenario = getById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }
        return scenario.getStartUpTxt();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void setStartUpTxt(SetStartUpTxtPara para) {
        LOGGER.info("更新想定启动文件：{}", para);
        if (!para.getEditCache()) {
            Scenario old = getById(para.getScenarioId());
            if (old == null) {
                throw new ServiceException("想定不存在");
            }
            List<String> startUpFiles = JacksonUtil.readListValue(old.getStartUpTxt(), String.class);
            if (!startUpFiles.contains(para.getStartUpTxt())) {
                throw new ServiceException("设置的文件不是启动文件");
            }
            Scenario scenario = new Scenario();
            scenario.setId(para.getScenarioId());
            scenario.setUsedStartTxt(para.getStartUpTxt());
            updateById(scenario);
            return;
        }

        String scenarioEditId = para.getScenarioEditId();
        if (StringUtils.isEmpty(scenarioEditId)) {
            throw new ServiceException("scenarioEditId不能为空");
        }

        String key = CustomerLockExecutor.SCENARIO_EDIT_LOCK + "#" + scenarioEditId;
        // 毫秒
        long expireTime = 10 * 60 * 1000;
        long acquireTime = 2000L;
        LockInfo lockInfo = null;
        try {
            lockInfo = lockTemplate.lock(key, expireTime, acquireTime);
            if (null != lockInfo) {

                //重新加载新的数据
                String localPath = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);
                LOGGER.info("启动文件已修改({})，重新加载缓存的想定工程:{}", para.getStartUpTxt(), localPath);
                openLocalScenario(scenarioEditId, para.getScenarioId(), para.getStartUpTxt(), localPath, null);

            }
        } finally {
            if (null != lockInfo) {
                boolean releaseLock = this.lockTemplate.releaseLock(lockInfo);
                if (!releaseLock) {
                    LOGGER.error("releaseLock fail,lockKey={},lockValue={}", lockInfo.getLockKey(), lockInfo.getLockValue());
                }
            }
        }
    }

    /**
     * 打开一个想定，想定编辑的入口
     *
     * @param scenarioId
     * @param startUpFile
     * @return 返回一个唯一标识打开的想定编辑缓存的id
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String open(Long scenarioId, String startUpFile, String editorServerInstanceId) {
        if (StringUtils.isNotEmpty(editorServerInstanceId)) {
            ServerInstanceUtil.setServerInstanceId(editorServerInstanceId);
        }
        Scenario scenario = getById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        String scenarioEditId;

        // 获取是否已存在打开的该想定缓存
        ScenarioEditCache scenarioEditCache = ScenarioCacheUtil.getCacheByScenarioId(scenarioId, startUpFile);
        if (Objects.nonNull(scenarioEditCache)) {
            // 如果该想定已经被打开，直接获取该想定打开的缓存ID，页面后续直接使用该ID来进行交互
            scenarioEditId = scenarioEditCache.getScenarioEditId();
            ScenarioCacheUtil.OpenScenarioInfo cacheInfo = ScenarioCacheUtil.getCacheInfo(scenarioEditId);
            cacheInfo.addUser(LoginUtil.currentUserId());
        } else {
            if (StringUtils.isBlank(startUpFile)) {
                startUpFile = scenario.getUsedStartTxt();
                LOGGER.info("启动文件为空，使用想定设置启动文件{}", startUpFile);
            }
            if (StringUtils.isBlank(startUpFile)) {
                throw new ServiceException("该想定未设置启动文件, 请设置后再使用");
            }
            scenarioEditId = UUID.fastUUID().toString(true);

            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            ArrayList<String> libraryPaths = new ArrayList<>();
            // 下载想定文件至本地目录
            String localPath = ScenarioCacheUtil.copyScenarioToWorkingDir(scenarioId, libraryPaths);
            stopWatch.stop();
            LOGGER.info("打开想定,准备本地文件耗时：{} s", stopWatch.getTotalTimeSeconds());
            openLocalScenario(scenarioEditId, scenarioId, startUpFile, localPath, libraryPaths);
            ScenarioNativeUtil.putEditorIdWithInstanceId(scenarioEditId, editorServerInstanceId);
        }

        // 添加任务
        try {
            TaskResultNotifyForm taskResultNotifyForm = new TaskResultNotifyForm();
            taskResultNotifyForm.setTaskId(scenarioEditId);
            taskResultNotifyForm.setType(TaskTypeEnum.SCENARIO_EDIT.getCode());
            taskResultNotifyForm.setStatus(TaskStatusEnum.RUNNING.getCode());
            taskResultNotifyForm.setUserId(LoginUtil.currentUserId());
            // 增加想定ID
            taskResultNotifyForm.setScenarioId(ScenarioCacheUtil.getScenarioId(scenarioEditId));
            taskResultNotifyForm.setScenarioName(ScenarioCacheUtil.getScenarioName(scenarioEditId));
            taskResultNotifyForm.setStartupFileName(ScenarioCacheUtil.getStartUpCache(scenarioEditId));
            taskFeignClient.notify(taskResultNotifyForm);
        } catch (Exception e) {
            LOGGER.error("添加任务至任务管理异常", e);
        }

        return scenarioEditId;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void close(String scenarioEditId, Long userId) {
        removeScenarioFromCache(scenarioEditId, userId);
    }

    @Override
    public void close(String scenarioEditId) {
        removeScenarioFromCacheForAllUser(scenarioEditId);
    }

    private void platformTypesTreeFilter(List<PlatformTypeVo> roots, String spatialDomain, String searchKey) {
        //搜索过滤
        BaseTreeUtil.filterTreeList(roots, PlatformTypeVo::getChildren, vo -> {
            boolean ok = StringUtils.isEmpty(spatialDomain) || vo.getSpatialDomain().equals(spatialDomain);
            ok = ok && StringUtils.isEmpty(searchKey) || vo.getName().toLowerCase().contains(searchKey.toLowerCase());
            return ok;
        });
    }

    @Override
    public List<PlatformTypeVo> platformTypes(String scenarioEditId, String spatialDomain, Boolean ignoreWpn, String searchKey) {
        String types = ScenarioNativeUtil.getInstance().GetPlatformTypes(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformTypeVo> roots = LibResultUtil.handleList(types, PlatformTypeVo.class);

        platformTypesTreeFilter(roots, spatialDomain, searchKey);

        ArrayList<PlatformTypeVo> allVo = new ArrayList<>();
        TreeUtil.treeToList(roots, allVo, PlatformTypeVo::getChildren);

        List<PlatformTypeVo> collect = allVo.stream()
                .filter(typeVo -> StringUtils.isEmpty(spatialDomain) || typeVo.getSpatialDomain().equals(spatialDomain))
                .filter(typeVo -> StringUtils.isEmpty(searchKey) || typeVo.getName().toLowerCase().contains(searchKey.toLowerCase()))
                .collect(Collectors.toList());

        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);

        List<ScenarioLibraryLink> linkList = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        List<ParaModule> allList = new ArrayList<>();
        for (ScenarioLibraryLink link : linkList) {
            List<ParaModule> list = paraModuleService.lambdaQuery()
                    .eq(ParaModule::getLibraryId, link.getLibraryId())
                    .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                    .list();
            allList.addAll(list);
        }
        Map<String, ParaModule> moduleMap = CommonUtil.toMap(allList, ParaModule::getModule);

        for (PlatformTypeVo dto : collect) {
            ParaModule module = moduleMap.get(dto.getName());

            if (module != null) {
                if (StringUtils.contains(module.getClassification(), "武器平台")) {
                    dto.setWeapon(true);
                }

                dto.setSide(module.getSide());
                dto.setState(module.getState());
                dto.setSymbol(module.getSymbol());
                try {
                    dto.setThreeResourceId(Long.parseLong(module.getResources3d()));
                } catch (Exception ignored) {
                }
                try {
                    dto.setImageResourceId(Long.parseLong(module.getImage()));
                } catch (Exception ignored) {
                }
            }
        }

        if (ignoreWpn != null && ignoreWpn) {
            TreeUtil.remove(roots, PlatformTypeVo::getChildren, PlatformTypeVo::isWeapon);
        }

        return roots;
    }

    @Override
    public List<PlatformTypeVo> platformTypesForLc(String scenarioEditId, String spatialDomain, String searchKey) {
        String types = ScenarioNativeUtil.getInstance().GetPlatformTypes(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformTypeVo> roots = LibResultUtil.handleList(types, PlatformTypeVo.class);

        platformTypesTreeFilter(roots, spatialDomain, searchKey);

        // 树形转为列表
        List<PlatformTypeVo> allVo = new ArrayList<>();
        TreeUtil.treeToList(roots, allVo, PlatformTypeVo::getChildren);

        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        List<ScenarioLibraryLink> linkList = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        List<ParaModule> allList = new ArrayList<>();
        for (ScenarioLibraryLink link : linkList) {
            List<ParaModule> list = paraModuleService.lambdaQuery()
                    .eq(ParaModule::getLibraryId, link.getLibraryId())
                    .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                    .list();
            allList.addAll(list);
        }
        Map<String, ParaModule> moduleMap = CommonUtil.toMap(allList, ParaModule::getModule);

        Set<String> allClassification = new HashSet<>();
        List<PlatformTypeVo> waitToAddClassification = new ArrayList<>();
        // 过滤name.equals("WSF_PLATFORM")
        allVo = allVo.stream().filter(a -> !"WSF_PLATFORM".equals(a.getName())).collect(Collectors.toList());
        for (PlatformTypeVo dto : allVo) {
            ParaModule module = moduleMap.get(dto.getName());

            String classification;
            if (module != null) {
                dto.setSide(module.getSide());
                dto.setState(module.getState());
                dto.setSymbol(module.getSymbol());
                try {
                    dto.setThreeResourceId(Long.parseLong(module.getResources3d()));
                } catch (Exception ignored) {
                }
                try {
                    dto.setImageResourceId(Long.parseLong(module.getImage()));
                } catch (Exception ignored) {
                }
                dto.setParentPath(module.getClassification());
                dto.setSpatialDomain("");
                classification = module.getClassification();
            } else {
                String appender = "其他平台".equals(dto.getSpatialDomain()) ? "其他" : dto.getSpatialDomain();
                dto.setParentPath("装备模型.平台模型." + appender);
                dto.setSpatialDomain("");
                classification = dto.getParentPath();
            }

            // 补充中间层级的分类
            String[] tmpClassificationSet = classification.split("\\.");
            List<String> tmpList = new ArrayList<>();
            for (String value : tmpClassificationSet) {
                tmpList.add(value);
                String s = String.join(".", tmpList);
                if (!allClassification.contains(s)) {
                    String[] split = s.split("\\.");
                    if (split.length >= 2) {
                        PlatformTypeVo platformTypeVo = new PlatformTypeVo();
                        platformTypeVo.setParentPath(s.substring(0, s.length() - 1 - split[split.length - 1].length()));
                        platformTypeVo.setSpatialDomain(split[split.length - 1]);
                        platformTypeVo.setName("WSF_PLATFORM");
                        waitToAddClassification.add(platformTypeVo);
                        allClassification.add(s);
                    }
                }
            }
        }
        allVo.addAll(waitToAddClassification);

        // 进行树形搭建
        PlatformTypeVo tmpRoot = new PlatformTypeVo();
        tmpRoot.setParentPath("装备模型");
        tmpRoot.setSpatialDomain("平台模型");

        // 构造树结构
        List<PlatformTypeVo> tmpList = Collections.singletonList(tmpRoot);
        while (!tmpList.isEmpty()) {
            List<PlatformTypeVo> newList = new ArrayList<>();
            for (PlatformTypeVo platformTypeVoTmp : tmpList) {
                String abPath = platformTypeVoTmp.getParentPath() + "." + platformTypeVoTmp.getSpatialDomain();
                // 找到直属的下级
                allVo.forEach(a -> {
                    String childParentPath = a.getParentPath();
                    if (childParentPath.equals(abPath)) {
                        platformTypeVoTmp.getChildren().add(a);
                        newList.add(a);
                    }
                });
            }
            tmpList = newList;
        }

        platformTypesTreeFilter(tmpRoot.getChildren(), spatialDomain, searchKey);
        // 进行国别分类操作
        List<String> countryList = new ArrayList<>();
        queryCountry(tmpRoot.getChildren(), countryList);
        countryList = countryList.stream().distinct().collect(Collectors.toList());

        List<PlatformTypeVo> list = new ArrayList<>();
        for (String country : countryList) {
            List<PlatformTypeVo> childrenList = new ArrayList<>();
            PlatformTypeVo platformTypeVo1 = new PlatformTypeVo();
            for (PlatformTypeVo child : tmpRoot.getChildren()) {
                PlatformTypeVo platformTypeVo = findLayersExceptLast(child, country);
                childrenList.add(platformTypeVo);
            }
            platformTypeVo1.setName(country);
            Collections.reverse(childrenList);
            platformTypeVo1.setChildren(childrenList);
            list.add(platformTypeVo1);
        }
        list.sort(Comparator.comparing(r -> "其他".equals(r.getName()) ? "\uFFFF" + r.getName() : r.getName()));
        return list;
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveToFile(String scenarioEditId) {
        //检查文件是否发生改动
        if (!ScenarioCacheUtil.fileHasChange(scenarioEditId)) {
            LOGGER.info("文件没有改变，跳过后续步骤");
            return;
        }

        LOGGER.info("保存想定工程到minio");
        //上传文件到minio
        String localPath = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);

        // 将想定保存至MINIO，忽略模型库的文件夹
        List<String> libraryPaths = ScenarioCacheUtil.getCacheInfo(scenarioEditId).getLibraryPaths();
        Long fileId = MinioUtil.zipAndUploadScenarioIgnoreLib(new File(localPath), libraryPaths, scenarioModeConfig.isParallel());
        // 将模型库也进行提交
        ScenarioCacheUtil.commitLibraryToCacheDir(new File(localPath), libraryPaths);

        List<String> list = ScenarioUtil.readStartUpTxtListLocal(localPath);
        String startUpTxtJson = JSON.toJSONString(list);

        //更新文件id
        Scenario scenario = new Scenario();
        scenario.setId(scenarioId);
        scenario.setStartUpTxt(startUpTxtJson);
        String startUpFile = ScenarioCacheUtil.getStartUpCache(scenarioEditId);
        //更新启动文件
        Scenario oldScenario = getById(scenarioId);
        if (StringUtils.isNotEmpty(startUpFile) && list.contains(startUpFile)) {
            scenario.setUsedStartTxt(startUpFile);
        } else if (StringUtils.isNotEmpty(oldScenario.getUsedStartTxt()) && !list.contains(oldScenario.getUsedStartTxt())) {
            scenario.setUsedStartTxt("");
        }
        scenario.setFileId(fileId);
        updateById(scenario);

        try {
            navigationJammerParameterService.saveCache(scenarioEditId);
        } catch (Exception e) {
            LOGGER.error("保存想定缓存数据失败", e);
        }

        //删除旧的想定文件
        Result<String> result = minioFeignClient.delete(oldScenario.getFileId());
        if (result.isFail()) {
            LOGGER.warn("删除旧的想定文件失败id:{},消息：{}", oldScenario.getFileId().toString(), result.getMsg());
        }

        //重置已经保存的MD5
        ScenarioCacheUtil.resetSavedFileMd5(scenarioEditId);

    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void clear(Long id) {
        scenarioRecycleService.deletePermanently(id, LoginUtil.currentUserId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void recover(Long id) {
        scenarioRecycleService.recover(id, LoginUtil.currentUserId());
    }

    @DownloadsCounter(bisFieldName = "scenarioId", type = DOWNLOADS_COUNTER_SCENARIO)
    @Override
    public void download(Long scenarioId, HttpServletResponse response, String scenarioEditId, String type) throws IOException {
        Scenario scenario = getById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }
        // 是否处于编辑状态
        boolean isEdit = !(StringUtils.isEmpty(scenarioEditId) || "undefined".equals(scenarioEditId));
        List<ScenarioLibraryLink> linkList = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        ServletOutputStream outputStream = response.getOutputStream();

        String srcDir = null;
        String startupFile = scenario.getUsedStartTxt();
        List<String> linkLibraryList = linkList.stream().map(ScenarioLibraryLink::getLibraryPath).distinct().collect(Collectors.toList());
        if (!isEdit) {
            if (linkList.isEmpty()) {
                if (type == null || type.equals("txt")) {
                    CommonUtil.setHeaderFileName(response, scenario.getScenarioName() + ".zip");
                    Long fileId = scenario.getFileId();
                    if (fileId == null) {
                        throw new ServiceException("想定文件id不存在");
                    }
                    try (InputStream input = new BufferedInputStream(xMinioClient.get(fileId), 1 << 20)) {
                        byte[] buffer = new byte[1 << 20];
                        int len;
                        while ((len = input.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, len);
                        }
                    }
                    return;
                }
                //无模型库,转发到minio服务
                File file = MinioUtil.downloadAndUnzipFile(scenario.getFileId(), ScenarioCacheUtil.getScenarioCacheUuidPath());
                String[] list = file.list();
                assert list != null;
                if (list.length != 1) {
                    throw new ServiceException("想定文件结构错误");
                }
                srcDir = file.getAbsolutePath() + "/" + list[0];
            } else {
                CommonUtil.setHeaderFileName(response, scenario.getScenarioName() + ".zip");
                srcDir = ScenarioCacheUtil.copyScenarioToWorkingDir(scenarioId, new ArrayList<>());
            }
        } else {
            // 拷贝一份当前最新的想定目录
            srcDir = ScenarioCacheUtil.getScenarioLocalCopy(scenarioEditId);
            startupFile = ScenarioCacheUtil.getStartUpCache(scenarioEditId);
            ScenarioCacheUtil.OpenScenarioInfo info = ScenarioCacheUtil.getCacheInfo(scenarioEditId);
            linkLibraryList = info.getLibraryPaths();
        }

        String dstDir = null;
        try {
            // 进行转换
            dstDir = ScenarioFormatTransferUtil.exportTo(srcDir, type, startupFile, linkLibraryList);

            CommonUtil.setHeaderFileName(response, scenario.getScenarioName() + ".zip");
            ParallelUtil.zip(outputStream, StandardCharsets.UTF_8, true, pathName -> true, new File(dstDir));
        } finally {
            ScenarioCacheUtil.safeCleanCache(srcDir);
            ScenarioCacheUtil.safeCleanCache(dstDir);
        }

        outputStream.flush();
        outputStream.close();
    }

    @Override
    public void downloadBatch(ScenarioBatchDownloadRequest request, OutputStream output) {
        List<Long> scenarioIds = request.getScenarioIds();
        if (CollectionUtils.isEmpty(scenarioIds)) {
            throw new ServiceException("未选择想定");
        }

        String type = request.getType();
        if (StringUtils.isBlank(type)) {
            type = "txt";
        }

        Path dir;
        try {
            dir = Files.createTempDirectory("vire-");
        } catch (IOException e) {
            log.error("创建临时目录失败");
            throw new ServiceException("创建临时目录失败");
        }

        ExecutorService executors = Executors.newFixedThreadPool(Math.min(20, scenarioIds.size()));
        List<Future<?>> futures = new ArrayList<>();
        for (Long scenarioId : scenarioIds) {
            String finalType = type;
            Future<?> future = executors.submit(() -> {
                createScenarioZipFileAtDir(scenarioId, finalType, dir.toAbsolutePath().toString());
            });
            futures.add(future);
        }

        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (InterruptedException | ExecutionException e) {
                log.error("想定下载任务执行失败", e);
                throw new ServiceException(e);
            }
        }

        try {
            ZipUtil.zipFile(dir.toFile(), output, true);

            // 增加下载次数
            scenarioIds.forEach(item -> downloadsCounterService.increase(DOWNLOADS_COUNTER_SCENARIO,item));
        } catch (IOException e) {
            log.error("压缩想定失败");
            throw new ServiceException("压缩想定失败");
        } finally {
            FileUtils.deleteQuietly(dir.toFile());
        }
    }

    private void createScenarioZipFileAtDir(Long scenarioId, String type, String dir) {
        Scenario scenario = getById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        String srcDir;
        List<ScenarioLibraryLink> linkList = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        List<String> linkLibraryList = linkList.stream().map(ScenarioLibraryLink::getLibraryPath).distinct().collect(Collectors.toList());
        if (linkList.isEmpty()) {
            File scenarioZipFile = MinioUtil.downloadAndUnzipFile(scenario.getFileId(), ScenarioCacheUtil.getScenarioCacheUuidPath());
            String[] files = scenarioZipFile.list();
            if (files == null || files.length != 1) {
                throw new ServiceException("想定文件结构错误");
            }
            srcDir = scenarioZipFile.getAbsolutePath() + "/" + files[0];
        } else {
            srcDir = ScenarioCacheUtil.copyScenarioToWorkingDir(scenarioId, new ArrayList<>());
        }

        String dstDir = null;
        try {
            String startupFile = scenario.getUsedStartTxt();
            dstDir = ScenarioFormatTransferUtil.exportTo(srcDir, type, startupFile, linkLibraryList);

            String scenarioName = scenario.getScenarioName();
            OutputStream output = Files.newOutputStream(Paths.get(dir, scenarioName + ".zip"));
            ParallelUtil.zip(output, StandardCharsets.UTF_8, true, pathName -> true, new File(dstDir));
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            ScenarioCacheUtil.safeCleanCache(srcDir);
            ScenarioCacheUtil.safeCleanCache(dstDir);
        }
    }

    @DownloadsCounter(bisFieldName = "scenarioId", type = DOWNLOADS_COUNTER_SCENARIO)
    @SneakyThrows
    @Override
    public void downloadWithSimpleSet(Long scenarioId, Long simpleSetId, int[] simpleIndexArray, String fzsc, HttpServletResponse response) {
        //设置文件名为时间戳
        CommonUtil.setHeaderFileName(response, System.currentTimeMillis() + ".zip");
        response.getOutputStream().flush();

        ExperimentSimpleSet simpleSet = simpleSetProvider.getById(simpleSetId);
        if (simpleSet == null) {
            throw new ServiceException("样本不存在");
        }
        ExperimentDesign design = designProvider.getById(simpleSet.getDesignId());
        if (design == null) {
            throw new ServiceException("方案找不到");
        }

        //获取本地缓存
        String localPath = ScenarioCacheUtil.copyScenarioToWorkingDir(scenarioId, new ArrayList<>());
        try {

            //项目文件夹
            File projectDir = new File(localPath);

            String dataJson = simpleSet.getData();
            if (StringUtils.isEmpty(dataJson)) {
                //json为空
                throw new ServiceException("样本为空");
            }
            List<Map<String, Object>> dataMap = JacksonUtil.readMapListValue(dataJson);
            List<Map<String, Object>> finalDataMap = dataMap;
            if (ArrayUtils.isNotEmpty(simpleIndexArray)) {
                dataMap = Arrays.stream(simpleIndexArray)
                        .mapToObj(finalDataMap::get)
                        .collect(Collectors.toList());
            }

            replaceToMacro(design.getId(), design, localPath, dataMap);

            String startupFileName = FileUtil.getPrefix(design.getStartupFile());
            writeMultiSimpleFiles(startupFileName, projectDir, dataMap, simpleIndexArray);

            // 替换启动脚本仿真时长及蒙特卡洛仿真次数
            if (Objects.nonNull(fzsc)) {
                File startupFile = new File(projectDir, startupFileName);
                String filePath = Paths.get(startupFile.getPath()).toString() + ".txt";
                fileReplacerEndTime(filePath, "end_time " + fzsc);
            }

            //写入数据采集脚本文件
//            List<SimulationMetrics> metrics = simulationMetricsMapper.selectList(Wrappers.lambdaQuery(SimulationMetrics.class)
//                    .eq(SimulationMetrics::getDesignId, design.getId())
//                    .eq(SimulationMetrics::getIsDelete, CommonConstants.FALSE)
//                    .eq(SimulationMetrics::getType, SimulationMetricsType.EXPERIMENT));
//            writeMetricsFiles(design.getStartupFile(), projectDir, metrics);

            LOGGER.info("压缩并返回数据流");
            ParallelUtil.zip(response.getOutputStream(), StandardCharsets.UTF_8, true, name -> true, projectDir);

        } finally {
            //删除复制的文件夹
            ScenarioCacheUtil.safeCleanCache(localPath);
        }
    }

    private void fileReplacerEndTime(String filepath, String newContent) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(filepath), StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).contains("end_time")) {
                    lines.set(i, newContent);
                    break;
                }
            }
            Files.write(Paths.get(filepath), lines, StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void writeMetricsFiles(String startupFileName, File projectDir, List<SimulationMetrics> metrics) {
        if (CollectionUtil.isEmpty(metrics)) {
            LOGGER.info("没有需要采集的指标项，跳过采集文件添加");
            return;
        }
        Path metricsPath = Paths.get(projectDir.getAbsolutePath(), Constants.SCENARIO_METRICS_DIR_NAME);
        List<Long> metricsIds = metrics.stream().map(SimulationMetrics::getMetricsId).collect(Collectors.toList());
        List<MetricsInfo> metricsInfos = metricsInfoMapper.selectList(Wrappers.lambdaQuery(MetricsInfo.class)
                .in(MetricsInfo::getId, metricsIds));
        //将txt文件写入文件
        File startupFile = new File(projectDir, startupFileName);
        for (MetricsInfo metricsInfo : metricsInfos) {
            FileUtil.appendUtf8String("include_once " + metricsInfo.getTxtFileName(), startupFile);
            FileUtil.writeUtf8String(metricsInfo.getTxtContent(), metricsPath.resolve(metricsInfo.getTxtFileName()).toFile());
        }

    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public ScenarioVo saveAs(ScenarioSaveAsReq req) {
        if (req.isEdit()) {
            Long scenarioId = ScenarioCacheUtil.getScenarioId(req.getScenarioEditId());
            req.setScenarioId(scenarioId);
        }
        Scenario oldScenario = getById(req.getScenarioId());
        if (oldScenario == null) {
            throw new ServiceException("想定不存在");
        }
        if (StringUtils.isBlank(req.getNewScenarioName())) {
            req.setNewScenarioName(oldScenario.getScenarioName());
        }
        // 校验想定名称, 判重逻辑: 同一类型(想定/案例), 同一分组下名称不能重复, 同一用户
        LambdaQueryChainWrapper<Scenario> queryChainWrapper = this.lambdaQuery()
                .eq(Scenario::getScenarioName, req.getNewScenarioName())
                .eq(Scenario::getIsDelete, CommonConstants.FALSE)
                .eq(Scenario::getIsCase, Constants.IS_CASE_NO)
                .eq(Scenario::getGroupId, req.getToGroupId());

        Integer count = queryChainWrapper.count();
        if (count > 0) {
            throw new ServiceException("想定名称重复！");
        }

        Long userId = LoginUtil.currentUserId();
        Scenario newScenario = new Scenario();
        File zipFile = null;
        if (req.isEdit()) {
            String localPath = ScenarioCacheUtil.getScenarioLocalCache(req.getScenarioEditId());
            File localPathFile = new File(localPath);
            Path path = Paths.get(FileUtil.getTmpDirPath(), "scenarioSaveAs", UUID.fastUUID().toString(true));
            try {
                Files.createDirectories(path);
                zipFile = new File(path.toFile(), localPathFile.getName() + ".zip");
                zipFile.createNewFile();
            } catch (IOException e) {
                throw new ServiceException("想定压缩包创建失败");
            }
            ScenarioCacheUtil.zipScenarioIgnoreLib(req.getScenarioEditId(), zipFile);
        } else {
            Group toGroup = groupService.lambdaQuery()
                    .eq(Group::getId, req.getToGroupId())
                    .eq(Group::getIsCase, Constants.IS_CASE_NO)
                    .eq(Group::getIsDelete, CommonConstants.FALSE)
                    .eq(Group::getCreateBy, userId)
                    .one();
            if (toGroup == null) {
                throw new ServiceException("找不到项目");
            }
            zipFile = MinioUtil.downloadFile(oldScenario.getFileId());
        }
        try {
            //上传新文件
            Long fileId = MinioUtil.uploadScenario(zipFile);

            //保存新的想定信息
            BeanUtil.copyProperties(oldScenario, newScenario);
            newScenario.setId(null);
            newScenario.setGroupId(req.getToGroupId());
            newScenario.setFileId(fileId);
            newScenario.setIsCase(Constants.IS_CASE_NO);
            newScenario.setUserId(userId);
            newScenario.setCreatedBy(userId.toString());

            newScenario.setScenarioName(req.getNewScenarioName());
            newScenario.setDescribed(req.getNewDescribed());

            newScenario.setCreatedTime(null);
            newScenario.setUpdatedBy(null);
            save(newScenario);
        } catch (Exception e) {
            log.error("另存失败", e);
            throw new ServiceException("另存失败");
        } finally {
            FileUtil.del(FileUtil.getParent(zipFile, 1));
        }

        // 复制模型库关联信息
        scenarioLibraryLinkMapper.copyLibraryLink(oldScenario.getId(), newScenario.getId());

        if (req.isEdit()) {
            String localPath = ScenarioCacheUtil.getScenarioLocalCache(req.getScenarioEditId());
            // 将编辑中的文件提交至远程分支
            List<String> libraryPaths = ScenarioCacheUtil.getCacheInfo(req.getScenarioEditId()).getLibraryPaths();
            for (String str : libraryPaths) {
                String libraryDir = Paths.get(localPath, str).toAbsolutePath().toString();
                vcsService.createRemoteBranch(libraryDir, newScenario.getId());
            }
        } else {
            // 直接基于当前分支创建新分支
            List<ScenarioLibraryLink> libraryPaths = scenarioLibraryLinkMapper.getByScenarioId(oldScenario.getId());
            for (ScenarioLibraryLink link : libraryPaths) {
                ModelLibrary library = libraryService.getById(link.getLibraryId());
                ModelLibraryVersion version = modelLibraryVersionMapper.selectById(link.getLibraryVersionId());
                String originRemoteName = ScenarioCacheUtil.genScenarioRemoteBranchName(oldScenario.getId(), version.getId());
                String targetRemoteName = ScenarioCacheUtil.genScenarioRemoteBranchName(newScenario.getId(), version.getId());
                vcsService.createRemoteBranch(library.getUniqueId(), originRemoteName, targetRemoteName);
            }
        }

        return BeanUtil.copyProperties(newScenario, ScenarioVo.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void linkModelLibraryOnEdit(LinkModelLibraryOnEditReq req) {
        StopWatch stopWatchAll = new StopWatch("关联模型库耗时");
        stopWatchAll.start("更新数据库");
        Long scenarioId = ScenarioCacheUtil.getScenarioId(req.getScenarioEditId());
        Scenario scenario = getById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定查找失败");
        }

        List<ScenarioLibraryLink> oldLinkList = scenarioLibraryLinkMapper.getByScenarioId(scenarioId);
        List<ScenarioLibraryLink> lastPresentLinkList = new ArrayList<>();
        List<ScenarioLibraryLink> newLinkList = new ArrayList<>();
        Map<Long, ScenarioLibraryLink> oldLinkMap = CommonUtil.toMap(oldLinkList, ScenarioLibraryLink::getLibraryId);
        for (LinkModelLibraryOnEditReq.LinkParam linkParam : req.getLibraryLink()) {
            ScenarioLibraryLink oldLink = oldLinkMap.get(linkParam.getLibraryId());
            if (oldLink != null) {
                lastPresentLinkList.add(oldLink);
                boolean versionEq = Objects.equals(oldLink.getLibraryVersionId(), linkParam.getVersionId());
                if (!versionEq) {
                    //版本号变更
                    ScenarioLibraryLink newLink = BeanUtil.copyProperties(oldLink, ScenarioLibraryLink.class);
                    newLink.setLibraryVersionId(linkParam.getVersionId());
                    //更新
                    scenarioLibraryLinkMapper.updateById(newLink);
                    newLinkList.add(newLink);
                } else {
                    //未发生改变
                    newLinkList.add(oldLink);
                }
                continue;
            }

            ModelLibrary newLibrary = libraryService.getById(linkParam.getLibraryId());
            if (newLibrary == null || Objects.equals(newLibrary.getIsDelete(), CommonConstants.TRUE)) {
                throw new ServiceException("关联的模型库不存在");
            }

            //新增的
            ScenarioLibraryLink newLink = new ScenarioLibraryLink();
            newLink.setScenarioId(scenarioId);
            newLink.setLibraryId(linkParam.getLibraryId());
            newLink.setLibraryVersionId(linkParam.getVersionId());
            newLink.setLibraryPath(newLibrary.getNameEn());
            //添加新增的记录
            scenarioLibraryLinkMapper.insert(newLink);
            newLinkList.add(newLink);
        }
        //删除没有匹配到的模型库记录
        List<ScenarioLibraryLink> needRemoveLinkList = oldLinkList.stream().filter(e -> !lastPresentLinkList.contains(e)).collect(Collectors.toList());
        List<Long> linkIds = needRemoveLinkList.stream().map(ScenarioLibraryLink::getLibraryLinkId).collect(Collectors.toList());
        if (!linkIds.isEmpty()) {
            scenarioLibraryLinkMapper.deleteBatchIds(linkIds);
        }

        String localCache = ScenarioCacheUtil.getScenarioLocalCache(req.getScenarioEditId());
        String startupFile = ScenarioCacheUtil.getStartUpCache(req.getScenarioEditId());
        File startFile = new File(localCache, startupFile);
        if (!startFile.exists()) {
            throw new ServiceException("缓存文件不存在");
        }
        stopWatchAll.stop();


        //更新本地缓存文件
        stopWatchAll.start("更新本地缓存文件");
        File projectDir = new File(localCache);
        Map<String, String> fileContentMap = updateLibraryLinkOnTxt(startFile, projectDir, newLinkList);
        stopWatchAll.stop();

        //如果内容不相同需要更新远端
        stopWatchAll.start("更新minio");
        if (!fileContentMap.isEmpty()) {
            updateScenarioMinioFile(scenario.getFileId(), fileContentMap);
        }
        stopWatchAll.stop();

        stopWatchAll.start("关联本地模型库");
        //重新设置模型库关联
        ScenarioCacheUtil.reLinkLibrary(req.getScenarioEditId());
        stopWatchAll.stop();

        stopWatchAll.start("重新打开想定");
        //重新加载新的数据
        LOGGER.info("重新加载缓存的想定工程:{}", localCache);
        openLocalScenario(req.getScenarioEditId(), scenarioId, startupFile, localCache, null);
        stopWatchAll.stop();

        LOGGER.info("关联模型库耗时统计：{}", stopWatchAll.prettyPrint(TimeUnit.MILLISECONDS));
    }

    /**
     * 更新想定文件中对模型库的引用(file_path include_once)
     *
     * @param startUpFile
     * @param projectDir
     * @param allLinkList
     * @return
     */
    private Map<String, String> updateLibraryLinkOnTxt(File startUpFile, File projectDir, List<ScenarioLibraryLink> allLinkList) {
        Path basePath = Paths.get(projectDir.getParentFile().getAbsolutePath());
        Map<String, String> fileContentMap = new HashMap<>();
        String startupContent = FileUtil.readUtf8String(startUpFile);
        String libraryInclude = getModelLibraryInclude();
        if (!startupContent.contains(libraryInclude) && !allLinkList.isEmpty()) {
            startupContent = libraryInclude + "\n\n" + startupContent;

            FileUtil.writeUtf8String(startupContent, startUpFile);

            String p1 = basePath.relativize(startUpFile.toPath()).toString();
            fileContentMap.put(p1, startupContent);
        } else if (startupContent.contains(libraryInclude) && allLinkList.isEmpty()) {
            startupContent = startupContent.replace(libraryInclude, "");
            startupContent = StrUtil.trimStart(startupContent);

            FileUtil.writeUtf8String(startupContent, startUpFile);

            String p1 = basePath.relativize(startUpFile.toPath()).toString();
            fileContentMap.put(p1, startupContent);
        }
        StringBuilder libraryTplALl = new StringBuilder();
        libraryTplALl.append(getModelLibraryComment()).append("\n");
        allLinkList.sort(Comparator.comparing(ScenarioLibraryLink::getScenarioId));
        for (ScenarioLibraryLink link : allLinkList) {
            String libraryTpl = getModelLibraryTpl(link.getLibraryPath());
            libraryTplALl.append(libraryTpl).append("\n");
        }
        File libraryIncludeFile = new File(projectDir, Constants.SCENARIO_LINK_LIB_DIR_NAME);
        if (!allLinkList.isEmpty()) {
            String libraryTplALlOld = "";
            if (libraryIncludeFile.exists()) {
                libraryTplALlOld = FileUtil.readUtf8String(libraryIncludeFile);
            }
            String libraryTplALlNew = libraryTplALl.toString();
            //对比导入模型库的差异
            if (!Objects.equals(libraryTplALlOld, libraryTplALlNew)) {
                //写入文件
                FileUtil.writeString(libraryTplALlNew, libraryIncludeFile, StandardCharsets.UTF_8);

                String p2 = basePath.relativize(libraryIncludeFile.toPath()).toString();
                fileContentMap.put(p2, libraryTplALlNew);
            }
        } else {
            //删除文件
            FileUtil.del(libraryIncludeFile);

            String p2 = basePath.relativize(libraryIncludeFile.toPath()).toString();
            //使用null表示删除
            fileContentMap.put(p2, null);
        }


        return fileContentMap;
    }

    private void updateScenarioMinioFile(Long fileId, Map<String, String> fileContentMap) {
        if (fileContentMap.isEmpty()) {
            return;
        }
        File file = MinioUtil.downloadFile(fileId);
        try (FileSystem zipFileSystem = FileSystemUtil.createZip(file.toPath().toString(), Charset.forName("GBK"))) {
            for (Map.Entry<String, String> entry : fileContentMap.entrySet()) {
                String path = entry.getKey();
                String content = entry.getValue();
                Path zipPath = zipFileSystem.getPath(path);
                if (content != null) {
                    try (ByteArrayInputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
                        Files.copy(inputStream, zipPath, StandardCopyOption.REPLACE_EXISTING);
                    }
                } else {
                    //使用null表示删除
                    Files.deleteIfExists(zipPath);
                }
            }
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }

        file = FileUtil.rename(file, UUID.fastUUID().toString(true) + ".zip", true);
        InputStreamMultipartFile multipartFile = new InputStreamMultipartFile("file", file);
        minioFeignClient.updateFile(fileId, multipartFile);

        try {
            FileUtil.del(FileUtil.getParent(file, 1));
        } catch (Exception ignored) {

        }
    }

    /**
     * 替换为宏定义
     */
    private void replaceToMacro(Long designId, ExperimentDesign design, String
            localPath, List<Map<String, Object>> dataMapList) {
        //平台属性因子
        List<ExperimentFactorFullVo> designFactors = factorService.getDesignFactors(designId);
        Map<String, List<ExperimentFactorFullVo>> collect = designFactors.stream()
                .filter(e -> StringUtils.isNotBlank(e.getPlatformName()))
                .collect(Collectors.groupingBy(ExperimentFactorFullVo::getPlatformName));
        List<SetMulitSampleParamDto> platformFactors = collect.values().stream()
                .map(list -> {
                    SetMulitSampleParamDto dto = new SetMulitSampleParamDto();
                    dto.setParamList(new ArrayList<>());
                    for (ExperimentFactorFullVo vo : list) {
                        String platformName = vo.getPlatformName();
                        dto.setPlatName(platformName);
                        SetMulitSampleParamDto.Param param = new SetMulitSampleParamDto.Param();
                        param.setOriName(vo.getParamName());
                        param.setVarName(vo.getName());
                        if (vo.getParamName().equals("latitude")) {
                            for (Map<String, Object> dataMap : dataMapList) {
                                String valueStr = dataMap.getOrDefault(param.getVarName(), "0").toString();
                                valueStr = checkNumber(valueStr);
                                BigDecimal value = new BigDecimal(valueStr);
                                if (value.signum() == 1) {
                                    dataMap.put(param.getVarName(), value.abs() + "n");
                                } else {
                                    dataMap.put(param.getVarName(), value.abs() + "s");
                                }
                            }
                        } else if (vo.getParamName().equals("longitude")) {
                            for (Map<String, Object> dataMap : dataMapList) {
                                String valueStr = dataMap.getOrDefault(param.getVarName(), "0").toString();
                                valueStr = checkNumber(valueStr);
                                BigDecimal value = new BigDecimal(valueStr);
                                if (value.signum() == 1) {
                                    dataMap.put(param.getVarName(), value.abs() + "e");
                                } else {
                                    dataMap.put(param.getVarName(), value.abs() + "w");
                                }
                            }
                        }
                        dto.getParamList().add(param);
                    }
                    return dto;
                })
                .collect(Collectors.toList());
        //替换平台变量为宏定义
        if (!platformFactors.isEmpty()) {
            String jsonStr = JacksonUtil.toJsonStr(platformFactors);
            String startupFullPath = new File(localPath, design.getStartupFile()).getAbsolutePath();
            String res = ScenarioNativeUtil.getInstance().SetMulitSampleParam(startupFullPath, jsonStr);
            LibResultUtil.validate(res);
        }
    }

    private String checkNumber(String valueStr) {
        if (!NumberUtil.isNumber(valueStr)) {
            log.warn("值不是数字");
            valueStr = "0";
        }
        return valueStr;
    }

    private static void writeMultiSimpleFiles(String startupFileName, File projectDir, List<Map<String, Object>> dataList, int[] simpleIndexArray) {
        Path experimentPath = Paths.get(projectDir.getAbsolutePath(), Constants.SCENARIO_MULTI_SIMPLE_DIR_NAME);
        Path csvPath = Paths.get(experimentPath.toString(), startupFileName + ".csv");
        File csvFile = csvPath.toFile();
        try (CsvWriter csvWriter = CsvUtil.getWriter(csvFile, StandardCharsets.UTF_8)) {
            csvWriter.writeBeans(dataList);
        }
        LOGGER.info("样本写入文件完成，文件路径：{}", csvFile.getAbsolutePath());

        Path path = Paths.get(experimentPath.toString(), startupFileName);
        File experimentDir = path.toFile();
        //如果存在，删除之前的文件夹,重新创建
        FileUtil.del(experimentDir);
        FileUtil.mkdir(experimentDir);
        //将所有文件写入为变量定义
        for (int i = 0; i < simpleIndexArray.length; i++) {
            File file = new File(experimentDir, StrUtil.format("DP_variable_file_{}.txt", simpleIndexArray[i]));
            FileUtil.del(file);
            dataList.get(i).forEach((key, value) -> {
                String variable = StrUtil.format("$define {} {}\n", key, value);
                FileUtil.appendUtf8String(variable, file);
            });
            LOGGER.info("写入变量文件{}个", dataList.size());
            LOGGER.info(String.format("文件名_DP_variable_file_%s.txt", simpleIndexArray[i]));
        }

    }

    @Override
    public List<Long> canViewScenarioIdCollection(Long userId) {
        return this.baseMapper.canViewScenarioIdCollection(userId);
    }

    @Override
    public boolean startSyncingThrowing(Long scenarioId) {
        Scenario scenario = getById(scenarioId);
        if (SyncRemoteRepositoryStatusEnum.SYNCING.name().equals(scenario.getStatus())) {
            String syncTime = scenario.getSyncTime();
            DateTime parse = DateUtil.parse(syncTime, "yyyy-MM-dd HH:mm:ss");
            if (parse.between(new Date(), DateUnit.SECOND) > 50 * 60) {
                throw new ServiceException("当前想定正在同步远程想定，请稍后再试");
            }
        }
        Scenario update = new Scenario();
        update.setId(scenarioId);
        update.setStatus(SyncRemoteRepositoryStatusEnum.SYNCING.name());
        updateById(update);
        return true;
    }

    @Override
    public boolean startSyncing(Long scenarioId) {
        Scenario scenario = getById(scenarioId);
        if (Objects.isNull(scenario) || CommonConstants.TRUE.equals(scenario.getIsDelete())) {
            return false;
        }

        if (SyncRemoteRepositoryStatusEnum.SYNCING.name().equals(scenario.getStatus())) {
            String syncTime = scenario.getSyncTime();
            DateTime parse = DateUtil.parse(syncTime, "yyyy-MM-dd HH:mm:ss");
            if (parse.between(new Date(), DateUnit.SECOND) > 50 * 60) {
                return false;
            }
        }

        Scenario update = new Scenario();
        update.setId(scenarioId);
        update.setStatus(SyncRemoteRepositoryStatusEnum.SYNCING.name());
        update.setSyncTime(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        updateById(update);
        return true;
    }

    @Override
    public boolean endSyncing(Long scenarioId) {
        Scenario update = new Scenario();
        update.setId(scenarioId);
        update.setStatus(SyncRemoteRepositoryStatusEnum.INIT.name());
        updateById(update);
        return true;
    }

    @Override
    public void manualSyncRemote(Long scenarioId) {
        Scenario scenario = getById(scenarioId);
        if (Objects.isNull(scenario) || CommonConstants.TRUE.equals(scenario.getIsDelete())) {
            throw new ServiceException("未找到想定");
        }
        if (CommonConstants.FALSE.equals(scenario.getIsRemote())) {
            throw new ServiceException("非远程想定，不能进行同步操作");
        }

        SyncRemoteRepositoryManager.execLock(SyncRemoteRepositoryTypeEnum.SCENARIO.name(), scenarioId, this::startSyncingThrowing);
        try {
            IScenarioService bean = SpringContextUtils.getBean(IScenarioService.class);
            bean.syncRemoteScenario(scenarioId);
        } catch (Exception e) {
            log.error("同步远程想定异常", e);
            throw new ServiceException("同步远程想定失败");
        } finally {
            this.endSyncing(scenarioId);
        }
    }

    /**
     * 同步远程模型库
     *
     * @param scenarioId
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void syncRemoteScenario(Long scenarioId) {
        Scenario scenario = getById(scenarioId);
        if (Objects.isNull(scenario) || CommonConstants.TRUE.equals(scenario.getIsDelete())) {
            throw new ServiceException("想定不存在");
        }

        // 执行克隆并拷贝至localPath
        String subDir = scenario.getSubDir();
        VcsService.RepositoryInfo info = vcsService.cloneShallowRemoteRepositoryToLocal(scenario.getRemoteUri(), scenario.getAccessToken(), scenario.getBranch(), subDir);
        String zipDir = LocalCacheUtil.genModelCommonCacheRandomPath("SyncRemoteScenario");
        try {
            if (info.getCommitHash().equals(scenario.getLastSyncCommit())) {
                // 相同不进行操作
                LOGGER.debug("当前想定无任何更新, 不执行同步");
                return;
            }
            String dirPath = info.getDir();
            if (StringUtils.isNotBlank(subDir)) {
                dirPath = Paths.get(dirPath, subDir).toString();
            }
            // fileId
            if (scenario.getFileId() != null) {
                Result<String> deleteScenario = minioFeignClient.delete(scenario.getFileId());
                if (deleteScenario.isFail()) {
                    LOGGER.warn("删除想定文件失败：{}", scenario.getFileId());
                }
            }

            // 删除封面
            if (StringUtils.isNotBlank(scenario.getCoverUrl())) {
                Result<String> deleteCoverFile = minioFeignClient.deleteByFullPath(scenario.getCoverUrl());
                if (deleteCoverFile.isFail()) {
                    String coverUrl = scenario.getCoverUrl();
                    LOGGER.warn("删除想定封面失败：{}", coverUrl);
                }
            }

            // 进行压缩上传
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            LOGGER.debug("压缩想定文件夹, {}", dirPath);
            // 删除word文件
            FileUtil.walkFiles(new File(dirPath), file -> {
                if (file.getName().endsWith("doc") || file.getName().endsWith("docx")) {
                    FileUtil.del(file);
                }
            });
            String zipFileStr = Paths.get(zipDir, "sync.zip").toAbsolutePath().toString();
            ParallelUtil.zip(dirPath, zipFileStr, true);
            stopWatch.stop();
            LOGGER.debug("压缩想定文件夹, {}, 耗时:{}", dirPath, stopWatch.getTotalTimeSeconds());

            long zipFileLength = new File(zipFileStr).length();

            //rst描述文件信息
            List<Map<String, Object>> rstInfoMapList = new ArrayList<>();
            //启动文件信息
            Map<String, String> startUpTxt = new HashMap<>();
            //读取压缩包信息
            ScenarioUtil.readScenarioZipFile(zipFileStr, rstInfoMapList, startUpTxt);
            Set<String> startUpTxtFileNameSet = startUpTxt.keySet();
            if (startUpTxtFileNameSet.isEmpty()) {
                throw new ServiceException("解析不到启动文件");
            }

            Map<String, Object> scenarioInfo;
            scenarioInfo = rstInfoMapList.stream().filter(m -> StringUtils.isNotEmpty((CharSequence) m.get("title"))).findFirst().orElseGet(() -> {
                Map<String, Object> map = new HashMap<>();
                //设置默认值
                map.put("title", scenario.getScenarioName());
                return map;
            });

            Scenario scenarioUpdate = new Scenario();

            //上传minio获得文件id
            MinioFileCommonVo uploadedScenarioFile = xMinioClient.upload(Constants.SCENARIO_FILE_BUCKET,
                    scenario.getScenarioName(), zipFileLength, Files.newInputStream(Paths.get(zipFileStr))
            );

            // 想定封面
            String coverName = (String) scenarioInfo.get(ScenarioUtil.COVER_NAME);
            byte[] coverBytes = (byte[]) scenarioInfo.get(ScenarioUtil.COVER_BYTES);
            String fullPath = null;
            if (coverBytes != null) {
                InputStreamMultipartFile coverFile = new InputStreamMultipartFile("file",
                        new ByteArrayInputStream(coverBytes), coverName, coverBytes.length);
                //上传封面，获取封面地址
                MinioFileCommonVo uploadedCoverFile = xMinioClient.upload(Constants.SCENARIO_COVER_BUCKET, coverFile);
                fullPath = uploadedCoverFile.getFullPath();
            }

            scenarioUpdate.setFileId(uploadedScenarioFile.getId());
            scenarioUpdate.setCoverUrl(fullPath);

            //按字母排序
            List<String> list = new ArrayList<>(startUpTxtFileNameSet);
            list.sort(String::compareTo);
            String startUp = JSON.toJSONString(list);
            scenarioUpdate.setStartUpTxt(startUp);
            String defaultStartup = (String) scenarioInfo.get("startup");
            if (StringUtils.isEmpty(defaultStartup) || !list.contains(defaultStartup)) {
                //优先选择含有end_time的文件,其次使用第一个txt文件
                defaultStartup = list.stream()
                        .filter(name -> startUpTxt.get(name).contains("end_time"))
                        .findFirst()
                        .orElseGet(() -> list.get(0));
            }
            scenarioUpdate.setUsedStartTxt(defaultStartup);

            //移除所有不需要的元素
            Iterator<Map.Entry<String, Object>> iterator = scenarioInfo.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, Object> entry = iterator.next();
                String key = entry.getKey();
                if (key.startsWith("__") && key.endsWith("__")) {
                    iterator.remove();
                }
            }

            //添加rst标签
            String tags = scenarioInfo.getOrDefault("tags", "").toString();
            ArrayList<String> tagList = new ArrayList<>();
            if (!tags.equals("n/a")) {
                //使用多种分隔符进行分隔
                List<String> collect = Arrays.stream(tags.split(Constants.SCENARIO_RST_TAG_SPLIT))
                        .filter(StringUtils::isNotBlank)
                        .collect(Collectors.toList());
                tagList.addAll(collect);
            }
            scenarioUpdate.setTags(JacksonUtil.toJsonStr(tagList));

            scenarioUpdate.setId(scenarioId);
            scenarioUpdate.setLastSyncCommit(info.getCommitHash());
            updateById(scenarioUpdate);
        } catch (Throwable e) {
            LOGGER.error("同步远程想定异常", e);
            throw new ServiceException(e.getMessage());
        } finally {
            try {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(info.getDir()));
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(zipDir));
            } catch (Exception ignore) {

            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void syncRemoteScenario(Long scenarioId, String dirPath, String commitHash) {
        Scenario scenario = getById(scenarioId);
        if (Objects.isNull(scenario) || CommonConstants.TRUE.equals(scenario.getIsDelete())) {
            throw new ServiceException("想定不存在");
        }

        // 执行克隆并拷贝至localPath
        String zipDir = LocalCacheUtil.genModelCommonCacheRandomPath("SyncRemoteScenario");
        try {
            if (commitHash.equals(scenario.getLastSyncCommit())) {
                // 相同不进行操作
                LOGGER.debug("当前想定无任何更新, 不执行同步");
                return;
            }
            // fileId
            if (scenario.getFileId() != null) {
                Result<String> deleteScenario = minioFeignClient.delete(scenario.getFileId());
                if (deleteScenario.isFail()) {
                    LOGGER.warn("删除想定文件失败：{}", scenario.getFileId());
                }
            }

            // 删除封面
            if (StringUtils.isNotBlank(scenario.getCoverUrl())) {
                Result<String> deleteCoverFile = minioFeignClient.deleteByFullPath(scenario.getCoverUrl());
                if (deleteCoverFile.isFail()) {
                    String coverUrl = scenario.getCoverUrl();
                    LOGGER.warn("删除想定封面失败：{}", coverUrl);
                }
            }

            // 进行压缩上传
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            LOGGER.debug("压缩想定文件夹, {}", dirPath);
            String zipFileStr = Paths.get(zipDir, "sync.zip").toAbsolutePath().toString();
            ParallelUtil.zip(dirPath, zipFileStr, true);
            stopWatch.stop();
            LOGGER.debug("压缩想定文件夹, {}, 耗时:{}", dirPath, stopWatch.getTotalTimeSeconds());

            long zipFileLength = new File(zipFileStr).length();

            //rst描述文件信息
            List<Map<String, Object>> rstInfoMapList = new ArrayList<>();
            //启动文件信息
            Map<String, String> startUpTxt = new HashMap<>();
            //读取压缩包信息
            ScenarioUtil.readScenarioZipFile(zipFileStr, rstInfoMapList, startUpTxt);
            Set<String> startUpTxtFileNameSet = startUpTxt.keySet();
            if (startUpTxtFileNameSet.isEmpty()) {
                throw new ServiceException("解析不到启动文件");
            }

            Map<String, Object> scenarioInfo;
            scenarioInfo = rstInfoMapList.stream().filter(m -> StringUtils.isNotEmpty((CharSequence) m.get("title"))).findFirst().orElseGet(() -> {
                Map<String, Object> map = new HashMap<>();
                //设置默认值
                map.put("title", scenario.getScenarioName());
                return map;
            });

            Scenario scenarioUpdate = new Scenario();

            //上传minio获得文件id
            MinioFileCommonVo uploadedScenarioFile = xMinioClient.upload(Constants.SCENARIO_FILE_BUCKET,
                    scenario.getScenarioName(), zipFileLength, Files.newInputStream(Paths.get(zipFileStr))
            );

            // 想定封面
            String coverName = (String) scenarioInfo.get(ScenarioUtil.COVER_NAME);
            byte[] coverBytes = (byte[]) scenarioInfo.get(ScenarioUtil.COVER_BYTES);
            String fullPath = null;
            if (coverBytes != null) {
                InputStreamMultipartFile coverFile = new InputStreamMultipartFile("file",
                        new ByteArrayInputStream(coverBytes), coverName, coverBytes.length);
                //上传封面，获取封面地址
                MinioFileCommonVo uploadedCoverFile = xMinioClient.upload(Constants.SCENARIO_COVER_BUCKET, coverFile);
                fullPath = uploadedCoverFile.getFullPath();
            }

            scenarioUpdate.setFileId(uploadedScenarioFile.getId());
            scenarioUpdate.setCoverUrl(fullPath);

            //按字母排序
            List<String> list = new ArrayList<>(startUpTxtFileNameSet);
            list.sort(String::compareTo);
            String startUp = JSON.toJSONString(list);
            scenarioUpdate.setStartUpTxt(startUp);
            String defaultStartup = (String) scenarioInfo.get("startup");
            if (StringUtils.isEmpty(defaultStartup) || !list.contains(defaultStartup)) {
                //优先选择含有end_time的文件,其次使用第一个txt文件
                defaultStartup = list.stream()
                        .filter(name -> startUpTxt.get(name).contains("end_time"))
                        .findFirst()
                        .orElseGet(() -> list.get(0));
            }
            scenarioUpdate.setUsedStartTxt(defaultStartup);

            //移除所有不需要的元素
            Iterator<Map.Entry<String, Object>> iterator = scenarioInfo.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, Object> entry = iterator.next();
                String key = entry.getKey();
                if (key.startsWith("__") && key.endsWith("__")) {
                    iterator.remove();
                }
            }

            //添加rst标签
            String tags = scenarioInfo.getOrDefault("tags", "").toString();
            ArrayList<String> tagList = new ArrayList<>();
            if (!tags.equals("n/a")) {
                //使用多种分隔符进行分隔
                List<String> collect = Arrays.stream(tags.split(Constants.SCENARIO_RST_TAG_SPLIT))
                        .filter(StringUtils::isNotBlank)
                        .collect(Collectors.toList());
                tagList.addAll(collect);
            }
            scenarioUpdate.setTags(JacksonUtil.toJsonStr(tagList));

            scenarioUpdate.setId(scenarioId);
            scenarioUpdate.setLastSyncCommit(commitHash);
            updateById(scenarioUpdate);
        } catch (Throwable e) {
            LOGGER.error("同步远程想定异常", e);
            throw new ServiceException(e.getMessage());
        } finally {
            try {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(dirPath));
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(zipDir));
            } catch (Exception ignore) {
            }
        }
    }

    /**
     * 递归查询国别
     *
     * @param list
     * @param countryList
     */
    private void queryCountry(List<PlatformTypeVo> list, List<String> countryList) {
        for (PlatformTypeVo platformTypeVo : list) {
            if (CollectionUtils.isEmpty(platformTypeVo.getChildren())) {
                if (StringUtils.isEmpty(platformTypeVo.getState()) || platformTypeVo.getState().equals("未定义")
                        || platformTypeVo.getState().equals("其他") || platformTypeVo.getState().equals("其它")) {
                    platformTypeVo.setState("其他");
                }
                countryList.add(platformTypeVo.getState());
            }
            queryCountry(platformTypeVo.getChildren(), countryList);
        }
    }

    /**
     * 国别类型进行过滤叶子节点数据
     *
     * @param root
     * @param country
     * @return
     */
    private PlatformTypeVo findLayersExceptLast(PlatformTypeVo root, String country) {
        if (root == null) return null;
        int totalLayers = getTotalLayers(root);
        return copyTreeExceptLastLayer(root, 1, totalLayers, country);
    }

    private PlatformTypeVo copyTreeExceptLastLayer(PlatformTypeVo node, int currentLayer, int totalLayers, String country) {
        PlatformTypeVo newNode = new PlatformTypeVo();
        newNode.setName(node.getName());
        newNode.setState(node.getState());
        newNode.setAdjustAngle(node.getAdjustAngle());
        newNode.setDescribed(node.getDescribed());
        newNode.setIcon(node.getIcon());
        newNode.setImageResourceId(node.getImageResourceId());
        newNode.setParentPath(node.getParentPath());
        newNode.setSide(node.getSide());
        newNode.setSpatialDomain(node.getSpatialDomain());
        newNode.setSymbol(node.getSymbol());
        newNode.setThreeResourceId(node.getThreeResourceId());

        if (currentLayer < totalLayers - 1) {
            List<PlatformTypeVo> children = node.getChildren();
            for (PlatformTypeVo child : children) {
                PlatformTypeVo newChild = copyTreeExceptLastLayer(child, currentLayer + 1, totalLayers - 1, country);
                int newTotalLayers = getTotalLayers(child);
                List<PlatformTypeVo> platformTypeVos = filterLastData(child, newTotalLayers, country);
                newChild.setChildren(platformTypeVos);
                newNode.addChild(newChild);
            }
        } else {
            List<PlatformTypeVo> platformTypeVos = filterLastData(node, totalLayers, country);
            newNode.setChildren(platformTypeVos);
        }
        return newNode;
    }

    private int getTotalLayers(PlatformTypeVo root) {
        if (root == null) return 0;
        int maxLayers = 0;
        List<PlatformTypeVo> children = root.getChildren();
        for (PlatformTypeVo child : children) {
            maxLayers = Math.max(maxLayers, getTotalLayers(child));
        }
        return maxLayers + 1;
    }

    private List<PlatformTypeVo> filterLastData(PlatformTypeVo node, int targetDepth, String country) {
        List<PlatformTypeVo> lastList = new ArrayList<>();
        collectNodesAtDepth(node, 1, targetDepth, lastList);
        List<PlatformTypeVo> result = new ArrayList<>();
        for (PlatformTypeVo platformTypeVo : lastList) {
            if (platformTypeVo.getState().equals(country)) {
                result.add(platformTypeVo);
            }
        }
        return result;
    }

    private void collectNodesAtDepth(PlatformTypeVo node, int currentDepth, int targetDepth, List<PlatformTypeVo> result) {
        if (node == null) return;
        if (currentDepth == targetDepth) {
            result.add(node);
            return;
        }
        for (PlatformTypeVo child : node.getChildren()) {
            collectNodesAtDepth(child, currentDepth + 1, targetDepth, result);
        }
    }

    @Override
    public void setScenarioConfig(ScenarioConfigSetRequest request) throws IOException {
        if (request.getScenarioEditId() != null) {
            setScenarioConfigInCache(request);
            return;
        }
        setScenarioConfigInZip(request);
    }

    private void setScenarioConfigInCache(ScenarioConfigSetRequest request) {
        com.vire.code.scenario.scenario.entity.dto.ScenarioConfig config = request.getConfig();
        if (config == null) {
            return;
        }

        String localPath = ScenarioCacheUtil.getScenarioLocalCache(request.getScenarioEditId());
        if (log.isDebugEnabled()) {
            log.debug("localPath: " + localPath);
        }

        File configFile = Paths.get(localPath, "scenario.vconfig").toFile();
        if (!configFile.exists()) {
            try {
                configFile.createNewFile();
            } catch (IOException e) {
                log.error("创建配置文件失败", e);
                throw new ServiceException("创建配置文件失败");
            }
        }

        try {
            ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
            mapper.writeValue(Files.newOutputStream(configFile.toPath()), config);
        } catch (IOException e) {
            log.error("写入配置文件失败", e);
            throw new ServiceException("写入配置文件失败");
        }
    }

    private void setScenarioConfigInZip(ScenarioConfigSetRequest request) {
        Long id = request.getScenarioId();
        com.vire.code.scenario.scenario.entity.dto.ScenarioConfig config = request.getConfig();

        Scenario scenario = baseMapper.selectById(id);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        Long scenarioFileId = scenario.getFileId();
        InputStream originalZipFileIStream = xMinioClient.get(scenarioFileId);
        if (originalZipFileIStream == null) {
            throw new ServiceException("想定文件不存在");
        }

        byte[] data = ScenarioArchiveHelper.setConfig(originalZipFileIStream, config);
        InputStream input = new ByteArrayInputStream(data);

        MultipartFile multipartFile = new InputStreamMultipartFile("file", input, "", data.length);
        minioFeignClient.updateFile(scenarioFileId, multipartFile);
    }

    @Override
    public com.vire.code.scenario.scenario.entity.dto.ScenarioConfig getScenarioConfig(Long scenarioId, String scenarioEditId) throws IOException {
        if (scenarioEditId != null) {
            return getScenarioConfigInCache(scenarioEditId);
        }
        return getScenarioConfigInZip(scenarioId);
    }

    private com.vire.code.scenario.scenario.entity.dto.ScenarioConfig getScenarioConfigInCache(String scenarioEditId) {
        String localPath = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);
        if (log.isDebugEnabled()) {
            log.debug("localPath: " + localPath);
        }

        File configFile = Paths.get(localPath, "scenario.vconfig").toFile();
        if (!configFile.exists()) {
            return new com.vire.code.scenario.scenario.entity.dto.ScenarioConfig();
        }

        try (InputStream is = Files.newInputStream(configFile.toPath())) {
            if (is.available() == 0) {
                return new com.vire.code.scenario.scenario.entity.dto.ScenarioConfig();
            }
            ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
            return mapper.readValue(is, com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.class);
        } catch (Exception e) {
            log.error("读取想定配置文件失败", e);
            throw new ServiceException("读取想定配置文件失败");
        }
    }

    private com.vire.code.scenario.scenario.entity.dto.ScenarioConfig getScenarioConfigInZip(Long scenarioId) throws IOException {
        Scenario scenario = baseMapper.selectById(scenarioId);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        Long scenarioFileId = scenario.getFileId();
        InputStream is = xMinioClient.get(scenarioFileId);

        return ScenarioArchiveHelper.readConfig(is);
    }

    @Override
    public void modifyMarkdown(long id, String markdown) {
        Scenario scenario = baseMapper.selectById(id);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        Long scenarioFileId = scenario.getFileId();
        InputStream originalZipFileIStream = xMinioClient.get(scenarioFileId);
        if (originalZipFileIStream == null) {
            throw new ServiceException("想定文件不存在");
        }

        ByteArrayOutputStream newZipFileOStream = new ByteArrayOutputStream();

        String fullFilePath = "";
        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(originalZipFileIStream);
             ZipArchiveOutputStream zou = new ZipArchiveOutputStream(newZipFileOStream)) {
            ZipArchiveEntry entry;
            while ((entry = zis.getNextZipEntry()) != null) {
                String entryName = entry.getName();

                if (StringUtils.isBlank(fullFilePath)) {
                    String[] pathSplits = StringUtils.split(entryName, "/");
                    fullFilePath = pathSplits[0] + "/doc/readme.md";
                }

                if (StringUtils.equals(entryName, fullFilePath)) {
                    continue;
                }

                zou.putArchiveEntry(new ZipArchiveEntry(entryName));
                IOUtils.copy(zis, zou);
                zou.closeArchiveEntry();
            }

            zou.putArchiveEntry(new ZipArchiveEntry(fullFilePath));
            IOUtils.write(markdown, zou, "UTF-8");
            zou.closeArchiveEntry();
        } catch (IOException e) {
            log.error("markdown修改失败", e);
            throw new ServiceException("markdown修改失败");
        }

        InputStream input = new ByteArrayInputStream(newZipFileOStream.toByteArray());
        MultipartFile multipartFile = new InputStreamMultipartFile("file", input, "", newZipFileOStream.size());
        minioFeignClient.updateFile(scenarioFileId, multipartFile);
    }

    Pattern markdownImgPicRegexp =
            Pattern.compile("!\\[[^]]*]\\((?<filename>.*?)(?=[\")])(?<optionalpart>\".*\")?\\)");

    @Override
    public String createMarkdownImage(long id, String filename, InputStream newFileIs) throws UnsupportedEncodingException {
        Scenario scenario = baseMapper.selectById(id);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        filename = FilenameUtils.getName(filename);

        Long scenarioFileId = scenario.getFileId();
        InputStream originalZipFileIStream = xMinioClient.get(scenarioFileId);
        if (originalZipFileIStream == null) {
            throw new ServiceException("想定文件不存在");
        }
        ByteArrayOutputStream newZipFileOStream = new ByteArrayOutputStream();

        String fullFilePath = "";
        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(originalZipFileIStream);
             ZipArchiveOutputStream zou = new ZipArchiveOutputStream(newZipFileOStream)) {
            ZipArchiveEntry entry;
            while ((entry = zis.getNextZipEntry()) != null) {
                String entryName = entry.getName();

                if (StringUtils.isBlank(fullFilePath)) {
                    String[] pathSplits = StringUtils.split(entryName, "/");
                    fullFilePath = pathSplits[0] + "/doc/images/" + filename;
                }

                if (StringUtils.equals(entryName, fullFilePath)) {
                    continue;
                }

                zou.putArchiveEntry(new ZipArchiveEntry(entryName));
                IOUtils.copy(zis, zou);
                zou.closeArchiveEntry();
            }

            zou.putArchiveEntry(new ZipArchiveEntry(fullFilePath));
            IOUtils.copy(newFileIs, zou);
            zou.closeArchiveEntry();
        } catch (IOException e) {
            log.error("图片新增失败", e);
            throw new ServiceException("图片新增失败");
        }

        InputStream input = new ByteArrayInputStream(newZipFileOStream.toByteArray());
        MultipartFile multipartFile = new InputStreamMultipartFile("file", input, "", newZipFileOStream.size());
        minioFeignClient.updateFile(scenarioFileId, multipartFile);

        return "/scenario-service/scenario/" + id + "/file-content?path=" + URLEncoder.encode("images/" + filename, "utf-8");
    }

    @Override
    public void activate(long id, String activationCode) {
        Scenario scenario = baseMapper.selectById(id);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        String serialNumber = scenario.getSerialNumber();
        if (serialNumber == null) {
            return;
        }

        String code = scenario.getActivationCode();
        if (StringUtils.isNotBlank(code)) {
            return;
        }

        try {
            ActivationCodeUtil.verify(activationCode, serialNumber);

            File tmpFile = Files.createTempFile("scenario", "zip").toFile();
            Long fileId = scenario.getFileId();
            if (fileId == null) {
                return;
            }
            MinioFileCommonVo fileInfo = xMinioClient.getFileInfo(fileId);
            xMinioClient.download(fileId, tmpFile);

            ByteArrayOutputStream bOut = new ByteArrayOutputStream();
            ScenarioCrypt.decryptArchive(tmpFile, bOut);

            byte[] data = bOut.toByteArray();
            MultipartFile multipartFile = new MockMultipartFile("files",
                    fileInfo.getOriginalName(), "application/zip", data);
            minioFeignClient.updateFile(fileId, multipartFile);

            scenario.setActivationCode(activationCode);
            baseMapper.updateById(scenario);
        } catch (Exception e) {
            log.error("想定激活失败,", e);
            throw new ServiceException("激活码错误");
        }
    }

    @Override
    public String getSerialNumbersText(List<Long> scenarioIds) {
        if (CollectionUtils.isEmpty(scenarioIds)) {
            return "";
        }

        List<Scenario> scenarios = baseMapper.selectList(
                Wrappers.<Scenario>lambdaQuery()
                        .select(Scenario::getId, Scenario::getSerialNumber)
                        .in(Scenario::getId, scenarioIds)
                        .isNotNull(Scenario::getSerialNumber)
                        .ne(Scenario::getSerialNumber, "")
                        .and(x -> x.eq(Scenario::getActivationCode, "")
                                .or()
                                .isNull(Scenario::getActivationCode)
                        )
        );

        StringBuilder sb = new StringBuilder();
        for (Scenario scenario : scenarios) {
            sb.append(scenario.getSerialNumber()).append("\n");
        }

        return sb.toString();
    }

    @Override
    public void activateMulti(String activationCodeFileText) {
        Pattern p = Pattern.compile("\\b([0-9A-Za-z]{3}-[0-9A-Za-z]{3})\\s+([0-9A-Za-z]{3}-[0-9A-Za-z]{3})\\b");
        Matcher m = p.matcher(activationCodeFileText);
        Map<String, String> serialActiviationCodeMap = new HashMap<>();
        while (m.find()) {
            serialActiviationCodeMap.put(m.group(1), m.group(2));
        }

        serialActiviationCodeMap.forEach((serial, activationCode) -> {
            Scenario scenario = baseMapper.selectOne(Wrappers.<Scenario>lambdaQuery()
                    .select(Scenario::getId, Scenario::getSerialNumber)
                    .eq(Scenario::getSerialNumber, serial)
                    .last("limit 1"));
            activate(scenario.getId(), activationCode);
        });
    }

    @Override
    public ScenarioReadmeGetResp getReadme(Long id) throws IOException {
        Scenario scenario = baseMapper.selectById(id);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        ScenarioReadmeGetResp resp = new ScenarioReadmeGetResp();
        Long scenarioFileId = scenario.getFileId();
        InputStream is = xMinioClient.get(scenarioFileId);

        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(is)) {
            ZipArchiveEntry zipEntry;
            while ((zipEntry = zis.getNextZipEntry()) != null) {
                String name = zipEntry.getName();
                boolean isDirectory = zipEntry.isDirectory();
                if (!isDirectory &&
                        StringUtils.containsIgnoreCase(name, "doc")
                        && StringUtils.containsIgnoreCase(name, "readme.md")) {
                    String text = IOUtils.toString(zis, StandardCharsets.UTF_8);
                    resp.setText(handleMarkdownImg(id, text));
                    break;
                }
            }
        }

        return resp;
    }

    private String handleMarkdownImg(Long id, String text) throws UnsupportedEncodingException {
        StringBuffer sb = new StringBuffer();
        Matcher matcher = markdownImgPicRegexp.matcher(text);
        while (matcher.find()) {
            String filename = matcher.group("filename");
            if (filename == null || StringUtils.startsWithAny(filename, "http", "https", "/")) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }
            String newUrl = "/scenario-service/scenario/" + id + "/file-content?path=" + URLEncoder.encode(filename, "utf-8");
            String newTag = matcher.group(0).replace(filename, newUrl);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(newTag));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    @Override
    public void getFileInScenario(Long id, String path, OutputStream os) throws IOException {
        Scenario scenario = baseMapper.selectById(id);
        if (scenario == null) {
            throw new ServiceException("想定不存在");
        }

        Long scenarioFileId = scenario.getFileId();
        InputStream is = xMinioClient.get(scenarioFileId);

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
    public int saveRating(Long id, ScenarioRatingSaveRequest request) {
        List<ScenarioRatingSaveRequest.Rating> ratings = request.getRatings();
        if (CollectionUtils.isEmpty(ratings)) {
            return 0;
        }

        for (ScenarioRatingSaveRequest.Rating rating : ratings) {
            RatingSaveRequest ratingSaveRequest = new RatingSaveRequest();
            ratingSaveRequest.setRating(rating.getRating());
            ratingSaveRequest.setType(RATING_TYPE_SCENARIO);
            ratingSaveRequest.setBusinessId(id);
            ratingSaveRequest.setDim(rating.getDim());
            ratingService.saveRating(ratingSaveRequest);
        }

        int ratingSum = ratings.stream().mapToInt(ScenarioRatingSaveRequest.Rating::getRating).sum();

        return Math.round((float) ratingSum / ratings.size());
    }

    @Override
    public void terrainUnZip(MultipartFile file, String scenarioEditId, String pointList) {
        try {
            File targetDir = Paths.get(terrain, file.getOriginalFilename().split("\\.")[0])
                    .toAbsolutePath().normalize().toFile();
            if (!targetDir.exists()) {
                Files.createDirectories(targetDir.toPath().getParent());
            }

            ParallelUtil.unzip(file.getInputStream(), targetDir);

            final Integer[] dtType = {0};
            Files.walkFileTree(targetDir.toPath(), new SimpleFileVisitor<Path>() {
                @Override
                public @NotNull FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) {
                    String name = file.getFileName().toString();
                    if (StringUtils.endsWithIgnoreCase(name, "dt0")) {
                        dtType[0] = 0;
                        return FileVisitResult.TERMINATE;
                    } else if (StringUtils.endsWithIgnoreCase(name, "dt1")) {
                        dtType[0] = 1;
                        return FileVisitResult.TERMINATE;
                    } else if (StringUtils.endsWithIgnoreCase(name, "dt2")) {
                        dtType[0] = 2;
                        return FileVisitResult.TERMINATE;
                    }
                    return FileVisitResult.CONTINUE;
                }
            });

            TerrainDTO terrainDTO = new TerrainDTO();
            terrainDTO.setDirPath(targetDir.toString());

            List<TerrainDTO.PointList> pointLists = JacksonUtil.readListValue(pointList, TerrainDTO.PointList.class);
            terrainDTO.setPointList(pointLists);

            String jsonStr = JacksonUtil.toJsonStr(terrainDTO);
            String res = ScenarioNativeUtil.getInstance().AddTerrain(ScenarioCacheUtil.getNativeId(scenarioEditId), jsonStr, dtType[0]);
            LibResultUtil.validate(res);
        } catch (Exception e) {
            log.error("地形配置错误", e);
            throw new ServiceException("地形配置错误");
        }
    }

    @Override
    public void importCsv(MultipartFile file, Long groupId, String scenarioName) {
        try {
            // 创建想定并打开获取想定缓存ID
            String scenarioEditId = createScenario(groupId, scenarioName, "csv");
            // 解析scv
            String string = IoUtil.readUtf8(file.getInputStream());
            List<Map<String, String>> dataList = (List<Map<String, String>>) (List) CsvUtil.getReader().read(string, Map.class);
            for (Map<String, String> map : dataList) {
                PlatformAddForm platformAddForm = new PlatformAddForm();
                platformAddForm.setName(map.get("name"));
                platformAddForm.setSide(map.get("side"));
                platformAddForm.setPlatType(map.get("type"));

                platformAddForm.setLongitude(
                        !map.get("longitude").contains(":") ? new BigDecimal(map.get("longitude").split("w")[0].split("e")[0]) :
                                new BigDecimal(EarthPositionCalculateUtil.dmsToDecimal(map.get("longitude").split("w")[0].split("e")[0])));
                platformAddForm.setLatitude(
                        !map.get("latitude").contains(":") ? new BigDecimal(map.get("latitude").split("n")[0].split("s")[0]) :
                                new BigDecimal(EarthPositionCalculateUtil.dmsToDecimal(map.get("latitude").split("n")[0].split("s")[0])));
                platformAddForm.setAltitude(new BigDecimal(map.get("altitude").split(" ")[0]));
                platformAddForm.setHeading(map.get("heading"));
                addPlatform(platformAddForm, scenarioEditId);
            }
            // 想定保存
            saveToFile(scenarioEditId);
            // 想定关闭
            close(scenarioEditId, LoginUtil.currentUserId());
        } catch (Exception e) {
            e.printStackTrace();
            log.debug("csv导入：" + e.getMessage());
        }
    }

    @SneakyThrows
    @Override
    public ScenarioVo scenarioMerge(ScenarioMergePara scenarioMergePara) {
        List<ScenarioMergePara.ScenarioMerge> scenarioMergeList = scenarioMergePara.getScenarioMergeList();
        List<String> fileAddressList = new ArrayList<>();
        String upperFile = null;
        for (ScenarioMergePara.ScenarioMerge scenarioMerge : scenarioMergeList) {
            Scenario scenario = getById(scenarioMerge.getScenarioId());
            File file = MinioUtil.downloadAndUnzipFile(scenario.getFileId(), ScenarioCacheUtil.getScenarioCacheUuidPath());
            if (StringUtils.isEmpty(upperFile)) {
                upperFile = file.getParent();
            }
            fileAddressList.add(file.listFiles()[0].toString());
        }
        Path newFolder = Paths.get(upperFile + "//scenarioMerge");
        Path sourceOne = Paths.get(fileAddressList.get(0));
        Path sourceTwo = Paths.get(fileAddressList.get(1));
        // 合并文件夹
        FolderFileUtil.mergeFolders(sourceOne, sourceTwo, newFolder);
        String filePath = Paths.get(newFolder.toString(), "scenarioMerge.zip").toAbsolutePath().toString();
        File zip = ParallelUtil.zip(FileUtil.file(filePath), StandardCharsets.UTF_8, true, pathName -> true, new File(newFolder.toString()));
        MockMultipartFile file = new MockMultipartFile("file", zip.getName(), "text/plain", new FileInputStream(zip));
        // 导入想定
        ScenarioVo addByFile = addByFile(scenarioMergePara.getGroupId(), null, file, Constants.IS_CASE_NO, "txt");

        // 清理缓存文件夹
        FolderFileUtil.delFolder(newFolder);
        return addByFile;
    }

    @SneakyThrows
    @Override
    public void scenarioMerge2(ScenarioMergePara scenarioMergePara) {
        // 获取不同想定平台信息
        List<PlatformVo> platformVoList = new ArrayList<>();
        List<ScenarioMergePara.ScenarioMerge> scenarioMergeList = scenarioMergePara.getScenarioMergeList();
        List<String> scenIds = new ArrayList<>();
        List<String> tags = new ArrayList<>();
        for (ScenarioMergePara.ScenarioMerge scenarioMerge : scenarioMergeList) {
            Scenario scenario = getById(scenarioMerge.getScenarioId());
            String scenarioEditIdOld = open(scenario.getId(), scenario.getUsedStartTxt(), null);
            scenIds.add(scenarioEditIdOld);
            String type = filterType(scenario.getTags());
            tags.add(type);
            String platformsJson = ScenarioNativeUtil.getInstance().GetPlatforms(ScenarioCacheUtil.getNativeId(scenarioEditIdOld));
            List<PlatformVo> platList = LibResultUtil.handleList(platformsJson, PlatformVo.class);
            platformVoList.addAll(platList);
        }
        if (!tags.get(0).equals(tags.get(1))) {
            throw new ServiceException("合并想定格式不一致");
        }

        // 创建想定并打开获取想定缓存ID
        String scenarioEditId = createScenario(scenarioMergePara.getGroupId(), scenarioMergePara.getScenarioName(), "txt");

        // 生成新建想定平台信息
        for (PlatformVo platformVo : platformVoList) {
            PlatformAddForm platformAddForm = new PlatformAddForm();
            Set<String> nameList = platformVoList.stream().map(PlatformVo::getName).collect(Collectors.toSet());
            // 生成平台名称不能重复，生成新的
            String genName = iPlatformService.getGenName(nameList, platformVo.getName());
            platformAddForm.setName(StringUtils.isEmpty(genName) ? platformAddForm.getName() : genName);
            platformAddForm.setPlatType(platformVo.getPlatType());
            platformAddForm.setSide(platformVo.getSide());
            platformAddForm.setLongitude(platformVo.getLongitude());
            platformAddForm.setLatitude(platformVo.getLatitude());
            platformAddForm.setAltitude(new BigDecimal(platformVo.getAltitude().split(" ")[0]));
            platformAddForm.setHeading(platformVo.getHeading());
            addPlatform(platformAddForm, scenarioEditId);
        }
        // 替换文件
        scenIds.forEach(x -> {
            copyFile(scenarioEditId, x);
            // 想定关闭
            close(x, LoginUtil.currentUserId());
        });
        // 想定保存
        saveToFile(scenarioEditId);
        // 想定关闭
        close(scenarioEditId, LoginUtil.currentUserId());
    }

    /**
     * 过滤标签格式类型
     *
     * @param tags
     * @return
     */
    @SneakyThrows
    private String filterType(String tags) {
        ObjectMapper objectMapper = new ObjectMapper();
        List<String> tagList = objectMapper.readValue(tags, new TypeReference<List<String>>() {
        });
        if (tagList.contains("doc")) {
            return "doc";
        } else if (tagList.contains("xml")) {
            return "xml";
        } else if (tagList.contains("csv")) {
            return "csv";
        } else {
            return "txt";
        }
    }

    /**
     * 创建新想定并打开获取缓存
     *
     * @param groupId
     * @param scenarioName
     * @return
     */
    private String createScenario(Long groupId, String scenarioName, String type) {
        // 生成一个空想定
        ScenarioAddForm scenarioAddForm = new ScenarioAddForm();
        scenarioAddForm.setScenarioName(scenarioName);
        scenarioAddForm.setGroupId(groupId);

        ModelLibrary library = modelLibraryMapper.selectOne(new LambdaQueryWrapper<ModelLibrary>().eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .eq(ModelLibrary::getName, "示例模型库"));
        if (Objects.isNull(library)) {
            throw new ServiceException("示例模型库不存在");
        }
        List<ScenarioAddForm.LinkParam> linkParams = new ArrayList<>();
        ScenarioAddForm.LinkParam linkParam = new ScenarioAddForm.LinkParam();
        linkParam.setLibraryId(library.getId());
        linkParams.add(linkParam);
        scenarioAddForm.setLibraryLink(linkParams);

        List<String> tagList = new ArrayList<>();
        tagList.add(type);
        scenarioAddForm.setTags(JacksonUtil.toJsonStr(tagList));
        scenarioAddForm.setFormat(type);
        ScenarioVo scenarioVo = saveScenario(scenarioAddForm, LoginUtil.currentUserId());
        // 打开新建想定获取缓存ID
        return open(scenarioVo.getId(), scenarioVo.getUsedStartTxt(), null);
    }

    @SneakyThrows
    private void copyFile(String scenarioEditIdNew, String scenarioEditIdOld) {
        String scenarioLocalCacheOld = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditIdOld);
        Path platformsOld = Paths.get(scenarioLocalCacheOld, "platforms");

        String scenarioLocalCacheNew = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditIdNew);
        Path platformsNew = Paths.get(scenarioLocalCacheNew, "platforms");
        // 复制
        FolderFileUtil.copyFolderNew(platformsOld, platformsNew);
    }

    /**
     * 添加平台
     *
     * @param platform
     * @param scenarioEditId
     */
    private void addPlatform(PlatformAddForm platform, String scenarioEditId) {
        String jsonString = JSON.toJSONString(platform);
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String s = ScenarioNativeUtil.getInstance().AddPlatform(nativeId, jsonString);
        LibResultUtil.validate(s);
    }


    @Override
    public void setDataCollectScheme(DataCollectSchemeSetRequest request) throws IOException {
        String scenarioEditId = request.getScenarioEditId();

        String scenarioPath = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);
        String startUpFilePath = ScenarioCacheUtil.getStartUpCache(scenarioEditId);

        com.vire.code.scenario.scenario.entity.dto.ScenarioConfig config = getScenarioConfigInCache(scenarioEditId);

        List<com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme> oriSchemes = config.getDataCollectSchemes();
        removeOriDataCollectSchemes(scenarioPath, startUpFilePath, oriSchemes);

        List<com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme> schemes = request.getSchemes();
        if (schemes == null) {
            return;
        }

        schemes.removeIf(s -> {
            List<String> enabledIndexes = s.getEnabledIndexes();
            return enabledIndexes == null || enabledIndexes.isEmpty();
        });

        for (com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme scheme : schemes) {
            String fileName = "data_collect_script/" + scheme.getName() + ".txt";
            scheme.setFileName(fileName);
            scheme.setStartupFilePath(startUpFilePath);
        }
        writeDataCollectSchemes(scenarioPath, startUpFilePath, schemes);

        config.setDataCollectSchemes(schemes);
        ScenarioConfigSetRequest scenarioConfigSetRequest = new ScenarioConfigSetRequest();
        scenarioConfigSetRequest.setScenarioEditId(scenarioEditId);
        scenarioConfigSetRequest.setConfig(config);
        setScenarioConfigInCache(scenarioConfigSetRequest);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PlatAndTypeListVo getPlatformAndTypes(Long id, String startupFile) {
        String scenarioEditId = open(id, startupFile, null);
        String platformsJson = ScenarioNativeUtil.getInstance().GetPlatforms(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformVo> platforms = LibResultUtil.handleList(platformsJson, PlatformVo.class);

        PlatAndTypeListVo vo = new PlatAndTypeListVo();
        String res = ScenarioNativeUtil.getInstance().GetPlatformTypes(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<PlatformTypeVo> platformTypes = LibResultUtil.handleList(res, PlatformTypeVo.class);

        List<PlatAndTypeListVo.Platform> platformVos = new ArrayList<>();
        if (platforms != null) {
            for (PlatformVo platform : platforms) {
                PlatAndTypeListVo.Platform platformVo = new PlatAndTypeListVo.Platform();
                platformVo.setName(platform.getName());
                platformVo.setSide(platform.getSide());
                platformVos.add(platformVo);
            }
        }

        List<PlatAndTypeListVo.Platform> platformTypeVos = new ArrayList<>();
        if (platformTypes != null) {
            TreeUtil.walk(platformTypes, PlatformTypeVo::getChildren, (platformType) -> {
                String name = platformType.getName();
                if (!StringUtils.equals(name, "WSF_PLATFORM")) {
                    PlatAndTypeListVo.Platform platformVo = new PlatAndTypeListVo.Platform();
                    platformVo.setName(platformType.getName());
                    platformVo.setSide(platformType.getSide());
                    platformTypeVos.add(platformVo);
                }
            });
        }

        vo.setPlatforms(platformVos);
        vo.setPlatformTypes(platformTypeVos);
        close(scenarioEditId, LoginUtil.currentUserId());

        return vo;
    }

    @Override
    public void createFile(ScenarioCreateFileForm scenarioCreateFileForm) throws IOException {
        String localCache = ScenarioCacheUtil.getScenarioLocalCache(scenarioCreateFileForm.getScenarioEditId());
        // 1.定位插入文件位置
        String fileLocation = traverseLocalCacheGetFileLocation(localCache, scenarioCreateFileForm.getParentFolder());
        // 2.校验并获取文件名称
        String fileName = validateAndGetFileName(scenarioCreateFileForm.getFileType(), scenarioCreateFileForm.getFileName());

        File file = FileUtil.file(fileLocation, fileName);
        if (FileTypeEnum.FILE.getFileType().equals(scenarioCreateFileForm.getFileType())) {
            FileUtil.touch(file);
        } else {
            FileUtil.mkdir(file);
        }
    }

    @Override
    public ScenarioTagStatisticsVO scenarioTagStatistics(ScenarioTagStatisticsForm scenarioTagStatisticsForm) {
        List<Scenario> scenarioList = selectListByScenarioTagStatisticsForm(scenarioTagStatisticsForm);
        return statisticsTagWithRatio(scenarioList, scenarioTagStatisticsForm.getKeyword());
    }

    @Override
    public void exportExcel(ScenarioTagStatisticsForm scenarioTagStatisticsForm, HttpServletResponse response) throws Exception {
        List<Scenario> scenarioList = selectListByScenarioTagStatisticsForm(scenarioTagStatisticsForm);

        AtomicReference<Long> serialNumber = new AtomicReference<>(1L);
        List<ScenarioExcelExportVO> collect = scenarioList.stream().map(scenario -> {
            ScenarioExcelExportVO exportVO = BeanUtil.toBean(scenario, ScenarioExcelExportVO.class);
            exportVO.setSerialNumber(serialNumber.getAndSet(serialNumber.get() + 1));
            exportVO.setCurrentUseStartUpTxt(scenario.getUsedStartTxt());
            exportVO.setCreatedTime(DateUtil.format(scenario.getCreatedTime(), DatePattern.NORM_DATETIME_PATTERN));

            String tags = com.vire.code.base.utils.StrUtils.strArrayConvertCommaSymbol(scenario.getTags());
            exportVO.setTags(tags);

            String startUpTxt = com.vire.code.base.utils.StrUtils.strArrayConvertCommaSymbol(scenario.getStartUpTxt());
            exportVO.setStartUpTxt(startUpTxt);

            return exportVO;
        }).collect(Collectors.toList());

        ExcelUtil.setResponse(response, "想定文件");


        EasyExcel.write(response.getOutputStream(), ScenarioExcelExportVO.class)
                .sheet("想定数据")
                .doWrite(collect);
    }

    private List<Scenario> selectListByScenarioTagStatisticsForm(ScenarioTagStatisticsForm scenarioTagStatisticsForm) {
        LambdaQueryWrapper<Scenario> queryWrapper = Wrappers.lambdaQuery(Scenario.class)
                .eq(Scenario::getIsCase, scenarioTagStatisticsForm.getIsCase())
                .like(StringUtils.isNotBlank(scenarioTagStatisticsForm.getKeyword()), Scenario::getTags, scenarioTagStatisticsForm.getKeyword());
        if (ObjectUtil.isNotNull(scenarioTagStatisticsForm.getGroupId())) {
            queryWrapper.eq(Scenario::getGroupId, scenarioTagStatisticsForm.getGroupId());
        } else if (Objects.equals(scenarioTagStatisticsForm.getIsCase(), Constants.IS_CASE_NO)) {
            queryWrapper.eq(Scenario::getCreatedBy, LoginUtil.currentUserId());
        }
        return list(queryWrapper);
    }

    private ScenarioTagStatisticsVO statisticsTagWithRatio(List<Scenario> scenarioList, String keyword) {
        // 1.统计次数
        Map<String, Long> countMap = new HashMap<>();

        // 2.TAG想定
        Map<String, List<ScenarioListInfoVo>> tagScenarioMap = new HashMap<>();
        long totalTagCount = 0L;

        List<ScenarioListInfoVo> scenarioListInfoVos = BeanUtil.copyToList(scenarioList, ScenarioListInfoVo.class);
        for (ScenarioListInfoVo scenario : scenarioListInfoVos) {
            String tagStr = scenario.getTags();
            if (StringUtils.isBlank(tagStr)) {
                continue;
            }
            List<String> tags = JacksonUtil.readValue(tagStr, new TypeReference<List<String>>() {
            });
            for (String tag : tags) {
                if (StringUtils.isNotBlank(keyword) && !tag.equals(keyword)) {
                    continue;
                }
                countMap.put(tag, countMap.getOrDefault(tag, 0L) + 1);
                List<ScenarioListInfoVo> scenarios = tagScenarioMap.getOrDefault(tag, new ArrayList<>());
                scenarios.add(scenario);
                tagScenarioMap.put(tag, scenarios);
                totalTagCount++;
            }

            String proxyUrl = minioFeignClient.getProxyUrl("/").getData();
            scenario.setCoverUrl(proxyUrl + scenario.getCoverUrl());
            String serialNumber = scenario.getSerialNumber();
            String code = scenario.getActivationCode();
            if (StringUtils.isNotBlank(serialNumber)) {
                scenario.setActivated(StringUtils.isNotBlank(code));
            } else {
                scenario.setActivated(true);
            }
        }
        // 2.计算占比
        long finalTotalTagCount = totalTagCount;
        List<ScenarioTagStatisticsVO.ScenarioTagStatisticsInfoVO> statisticsInfoList = countMap.entrySet().stream()
                .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                .limit(20)
                .map(entry -> {
                    String tag = entry.getKey();
                    Long count = entry.getValue();
                    BigDecimal divide = new BigDecimal(count).divide(new BigDecimal(finalTotalTagCount), 4, RoundingMode.HALF_UP);
                    return new ScenarioTagStatisticsVO.ScenarioTagStatisticsInfoVO(tag, count, divide);
                }).collect(Collectors.toList());

        // 3.获取最大占比
        BigDecimal maxRadio = statisticsInfoList.stream()
                .max(Comparator.comparing(ScenarioTagStatisticsVO.ScenarioTagStatisticsInfoVO::getRatio))
                .map(ScenarioTagStatisticsVO.ScenarioTagStatisticsInfoVO::getRatio)
                .orElse(BigDecimal.ZERO);

        // 4.获取本月新增
        BigDecimal currentMonthRadio = RatioCalculateUtil.calculateCurrentMonthRatio(scenarioList, Scenario::getCreatedTime);

        ScenarioTagStatisticsVO scenarioTagStatisticsVO = new ScenarioTagStatisticsVO();
        scenarioTagStatisticsVO.setScenarioTotal((long) scenarioList.size());
        scenarioTagStatisticsVO.setScenarioTagStatistics(statisticsInfoList);
        scenarioTagStatisticsVO.setTotal(finalTotalTagCount);
        scenarioTagStatisticsVO.setTagMaxRatio(maxRadio);
        scenarioTagStatisticsVO.setCurrentMonthCreatedRatio(currentMonthRadio);
        scenarioTagStatisticsVO.setTagScenarioMap(tagScenarioMap);
        return scenarioTagStatisticsVO;
    }

    private String validateAndGetFileName(String fileType, String fileName) {
        if (FileTypeEnum.FILE.getFileType().equals(fileType) && !com.vire.code.base.utils.FileUtils.hasFileSuffix(fileName)) {
            fileName = fileName + ".txt";
        }
        return fileName;
    }

    private String traverseLocalCacheGetFileLocation(String localCache, String parentFolder) throws IOException {
        if (StrUtils.isBlank(parentFolder)) {
            return localCache;
        }
        File file = FileUtil.file(localCache, parentFolder);
        if (!FileUtil.exist(file)) {
            throw new ServiceException("文件夹不存在");
        }
        return file.getAbsolutePath();
    }

    private void removeOriDataCollectSchemes(
            String scenarioPath,
            String startUpFilePath,
            List<com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme> schemes) throws IOException {
        if (CollectionUtils.isEmpty(schemes)) {
            return;
        }
        List<com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme> startupSchemes = new ArrayList<>();
        for (com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme scheme : schemes) {
            if (StringUtils.equals(startUpFilePath, scheme.getStartupFilePath())) {
                startupSchemes.add(scheme);
            }
        }
        if (CollectionUtils.isEmpty(startupSchemes)) {
            return;
        }

        for (com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme scheme : startupSchemes) {
            FileUtils.deleteQuietly(Paths.get(scenarioPath, scheme.getFileName()).toFile());
        }

        Path startupFilePath = Paths.get(scenarioPath, startUpFilePath);
        BufferedReader reader = IOUtils.toBufferedReader(new InputStreamReader(Files.newInputStream(startupFilePath)));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (StringUtils.startsWith(line, "include_once ")) {
                for (com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme scheme : startupSchemes) {
                    String includeStr = "include_once " + scheme.getFileName();
                    if (StringUtils.startsWith(line, includeStr)) {
                        line = StringUtils.replace(line, includeStr, "", -1);
                    }
                }
                if (StringUtils.isBlank(line)) {
                    continue;
                }
            }
            sb.append(line).append("\n");
        }

        String startUpFileContent = sb.toString();
        if (startUpFileContent.charAt(startUpFileContent.length() - 1) != '\n') {
            startUpFileContent += '\n';
        }

        FileUtils.writeStringToFile(startupFilePath.toFile(), startUpFileContent, StandardCharsets.UTF_8);
    }

    private void writeDataCollectSchemes(
            String scenarioPath,
            String startUpFilePath,
            List<com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme> schemes
    ) throws IOException {
        List<com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme> startupSchemes = new ArrayList<>();
        for (com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme scheme : schemes) {
            if (StringUtils.equals(startUpFilePath, scheme.getStartupFilePath())) {
                startupSchemes.add(scheme);
            }
        }
        if (CollectionUtils.isEmpty(startupSchemes)) {
            return;
        }

        File startupFile = Paths.get(scenarioPath, startUpFilePath).toFile();
        StringBuilder startupFileContent = new StringBuilder(FileUtils.readFileToString(startupFile, StandardCharsets.UTF_8));
        if (!startupFileContent.toString().endsWith("\n") && !startupFileContent.toString().endsWith("\r\n")) {
            startupFileContent.append("\n");
        }

        for (int i = 0; i < startupSchemes.size(); i++) {
            com.vire.code.scenario.scenario.entity.dto.ScenarioConfig.DataCollectScheme scheme = startupSchemes.get(i);
            String fileName = scheme.getFileName();

            startupFileContent.append("include_once ").append(fileName);
            if (i != startupSchemes.size() - 1) {
                startupFileContent.append('\n');
            }

            File scriptFile = Paths.get(scenarioPath, fileName).toFile();
            File parentFile = scriptFile.getParentFile();
            if (!parentFile.exists()) {
                parentFile.mkdirs();
            }

            String template = dataCollectSchemeService.getTemplateByName(scheme.getName());
            String script = dataCollectSchemeService.replaceVarValue(template, scheme.getEnabledIndexes());

            FileUtils.writeStringToFile(scriptFile, script, StandardCharsets.UTF_8);
        }

        FileUtils.writeStringToFile(startupFile, startupFileContent.toString(), StandardCharsets.UTF_8);
    }

}
