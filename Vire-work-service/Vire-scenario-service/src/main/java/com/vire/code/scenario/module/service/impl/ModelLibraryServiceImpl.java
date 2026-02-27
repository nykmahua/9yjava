package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.lock.annotation.Lock4j;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.utils.*;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryManager;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryStatusEnum;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryTypeEnum;
import com.vire.code.scenario.config.CustomerLockExecutor;
import com.vire.code.scenario.module.constant.GlobalConst;
import com.vire.code.scenario.module.entity.convert.para.IParaModuleConvert;
import com.vire.code.scenario.module.entity.dto.ComponentInfo;
import com.vire.code.scenario.module.entity.dto.IntegrationModelCategoryDto;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.form.para.ParaSaveModelLibrary;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.entity.vo.*;
import com.vire.code.scenario.module.enums.ModelCategoryEnum;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.enums.SideTypeEnum;
import com.vire.code.scenario.module.enums.StateEnum;
import com.vire.code.scenario.module.feign.IntegrateFeignClient;
import com.vire.code.scenario.module.feign.IntegrateModelCategoryFeign;
import com.vire.code.scenario.module.feign.IntegrationModelExportReq;
import com.vire.code.scenario.module.mapper.*;
import com.vire.code.scenario.module.service.*;
import com.vire.code.scenario.module.utils.*;
import com.vire.code.scenario.scenario.entity.dto.ModelLibraryConfig;
import com.vire.code.scenario.scenario.entity.model.ScenarioLibraryLink;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.scenario.utils.LibraryEncryptor;
import com.vire.code.utils.BaseUtils;
import com.vire.code.utils.SpringContextUtils;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 18:26
 */
@Service
@Slf4j
//@Transactional(rollbackFor = Exception.class)
@DependsOn({"modelLibraryImportUtil"})
public class ModelLibraryServiceImpl extends ServiceImpl<ModelLibraryMapper, ModelLibrary> implements IModelLibraryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ModelLibraryServiceImpl.class);

    @Autowired
    private IParaModuleService paraModuleService;

    @Autowired
    private IParaModuleJsonService paraModuleJsonService;

    @Autowired
    private IBehaviorProcessorMapService behaviorProcessorMapService;

    @Autowired
    private IBehaviorNodeService behaviorNodeService;

    @Autowired
    private IModelLiteratureMapService modelLiteratureMapService;

    @Autowired
    private IParaModuleConvert paraModuleConvert;

    @Autowired
    private IModelMetaInfoService modelMetaInfoService;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private IntegrateFeignClient integrateFeignClient;

    @Autowired
    private IModelCategoryFormService modelCategoryFormService;

    @Autowired
    private VcsService vcsService;

    @Autowired
    private InnerUserFeign userFeign;

    @Autowired
    private ModelLibraryCommitMapper modelLibraryCommitMapper;
    @Autowired
    private ModelLibraryVersionMapper modelLibraryVersionMapper;

    @Autowired
    private ScenarioLibraryLinkMapper scenarioLibraryLinkMapper;

    @Autowired
    private LibraryEncryptor libraryEncryptor;

    @Autowired
    private ModelLibraryMapper modelLibraryMapper;

    @Autowired
    private ParaModuleMapper paraModuleMapper;

    @Autowired
    private ParaModuleJsonMapper paraModuleJsonMapper;

    private static final String ANTENNA_PATTERN = "antenna_pattern";

    @Override
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#libraryId"}, acquireTimeout = 2000L)
    public void forLock(Long libraryId, Runnable task) {
        task.run();
    }

    @Override
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#libraryId"}, acquireTimeout = 2000L)
    public <T> T forLock(Long libraryId, Supplier<T> task) {
        return task.get();
    }

    @Override
    public ModelLibrary checkLibrary(Long libraryId) {
        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library) || CommonConstants.TRUE.equals(library.getIsDelete())) {
            throw new ServiceException("未找到模型库");
        }
        return library;
    }

    @SuppressWarnings({"DataFlowIssue", "ResultOfMethodCallIgnored"})
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void importByFile(Long libraryId, MultipartFile file, MultipartFile infoFile) throws Exception {

        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        // 校验参数
        BaseUtils.checkNotNull(file, "上传的模型库文件无效");
        BaseUtils.checkNotNull(file.getOriginalFilename(), "上传的文件名不能为空");
        BaseUtils.checkIsTrue(file.getOriginalFilename().toLowerCase().endsWith(".zip"), "模型库仅支持zip");
        if (infoFile != null) {
            BaseUtils.checkNotNull(infoFile, "上传的模型信息文件无效");
            String name = infoFile.getOriginalFilename().toLowerCase();
            BaseUtils.checkIsTrue(name.endsWith(".xls") || name.endsWith(".xlsx"), "补充文件支持xls和xlsx");
        }
        ModelLibrary oldLibrary = getById(libraryId);
        if (oldLibrary == null) {
            throw new ServiceException("模型库不存在");
        }

        String libraryUniqueId = oldLibrary.getUniqueId();
        // 检查当前模型库是否还有模型
        Integer count = modelLibraryCommitMapper.selectCount(new LambdaQueryWrapper<ModelLibraryCommit>()
                .eq(ModelLibraryCommit::getLibraryUniqueId, libraryUniqueId)
                .ne(ModelLibraryCommit::getName, "新建模型库")
                .isNotNull(ModelLibraryCommit::getCommitHash));
        if (count > 0) {
            // 建立模型库后存在空提交
            throw new ServiceException("当前模型库已存在文件变更，不允许上传模型库");
        }

        // 解析模型库zip文件, 返回上传的fileId
        analyseCompressFile(oldLibrary, file);
        // 将excel中的模型基本信息, 更新至数据库中
        LOGGER.info("模型库导入成功!");
    }


    /**
     * 1. 解析zip文件，获取平台列表和组件列表
     * 2. 去掉重复的平台/组件名称
     * 3. 入库并获取保存对应的模型json
     *
     * @param library
     * @param file
     * @return
     * @throws Exception
     */
    private void analyseCompressFile(ModelLibrary library, MultipartFile file) throws Exception {
        Long libraryId = library.getId();
        String libraryUniqueId = library.getUniqueId();
        if (Objects.isNull(file)) {
            throw new ServiceException("无法获取到上传文件");
        }

        // 文件目录
        String outputDir = LocalCacheUtil.obtainModelLibraryCacheRandomPath();

        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isBlank(originalFilename)) {
            throw new ServiceException("上传文件名称为空");
        }
        String compressTmpDir = LocalCacheUtil.obtainModelLibraryCacheRandomPath();
        FileUtil.mkdir(compressTmpDir);
        // 压缩包存储位置
        File diskFile = new File(compressTmpDir, originalFilename);

        String localPath = getModuleLibraryLocalPath(libraryId);
        String dirPath;
        try {
            LOGGER.info("将文件保存到临时目录：{}", diskFile.getAbsolutePath());
            //将文件存储在本地
            file.transferTo(diskFile);

            //解压到磁盘的目录
            LOGGER.info("正在解压文件到临时目录dest:{}", outputDir);
            File outFile = FileUtil.file(outputDir);
            ParallelUtil.unzip(diskFile, outFile, is -> {
                try {
                    return libraryEncryptor.decryptFile(is);
                } catch (IOException e) {
                    log.error("模型解密失败", e);
                    throw new ServiceException(e);
                }
            });

            // 获取压缩包中的第一个文件夹
            String[] list = outFile.list();
            if (Objects.isNull(list)) {
                throw new ServiceException("上传的压缩包至少包含一个文件夹");
            }
            if (list.length > 1) {
                throw new ServiceException("上传的压缩包只能包含一个文件夹");
            }
            // 临时模型库根目录
            dirPath = outFile.getAbsolutePath() + "/" + list[0];
            // 校验根目录下是否存在setup.txt
            if (!Files.exists(Paths.get(dirPath, ModelLibraryUtil.SET_UP_FILE_NAME).toAbsolutePath())) {
                throw new ServiceException("模型库根目录下不存在setup.txt文件");
            }

            FileUtil.copyContent(FileUtil.file(dirPath), FileUtil.file(localPath), true);
        } finally {
            try {
                FileUtil.del(compressTmpDir);
            } catch (Exception ignore) {
            }
        }

        initModelLibrary(libraryId, libraryUniqueId, dirPath, localPath);
    }

    /**
     * @param libraryId
     * @param libraryUniqueId
     * @param dirPath         模型库数据
     * @param localPath       模型库指定目录
     * @throws InterruptedException
     * @throws ExecutionException
     */
    private void initModelLibrary(Long libraryId, String libraryUniqueId, String dirPath, String localPath) throws InterruptedException, ExecutionException {
        Future<Result<String>> addResultFuture = null;
        AtomicBoolean commitResult = new AtomicBoolean(false);
        String outputDir = Paths.get(dirPath).getParent().toAbsolutePath().toString();
        try {
            // 初始化仓库
            String commitMsg = "v1.0.0";
            LOGGER.info("初始化模型库, {}", dirPath);
            ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();

            Long previewId = lastCommitId(libraryUniqueId);

            ModelLibraryCommit modelLibraryCommit = new ModelLibraryCommit();
            modelLibraryCommit.setLibraryUniqueId(libraryUniqueId);
            modelLibraryCommit.setName(commitMsg);
            modelLibraryCommit.setDescribed(commitMsg);
            modelLibraryCommitMapper.insert(modelLibraryCommit);
            Long startCommitId = modelLibraryCommit.getId();

            //上传文件
            addResultFuture = singleThreadExecutor.submit(
                    () -> {
                        // 初始化
                        StopWatch stopWatch = new StopWatch();
                        stopWatch.start();
                        // 只是做了一次提交
                        String commitHash = vcsService.commit(localPath, commitMsg);
                        commitResult.set(true);
                        stopWatch.stop();
                        log.info("模型库提交vcs完成, 耗时:{}", stopWatch.getTotalTimeSeconds());
                        return Result.success(commitHash);
                    });
            singleThreadExecutor.shutdown();

            StopWatch stopWatch = new StopWatch();
            stopWatch.start("模型库解析入库");

            // 处理模型库中带的体系信息和描述信息
            List<LibraryModelInfoImport> platformDescriptionList = dealPlatformCategoryInfoAndDescriptionInModelLibraryDir(dirPath, libraryId, libraryUniqueId, startCommitId, previewId);

            String jsonFilePath = ModelLibraryImportUtil.getModelLibraryJsonFile(dirPath);
            // 处理引擎返回的Json文件
            paraModuleService.dealModelFromModelLibrary(jsonFilePath, libraryId, libraryUniqueId, localPath, startCommitId, platformDescriptionList);
            stopWatch.stop();
            LOGGER.info("模型库解析入库完成, 耗时{}", stopWatch.getTotalTimeSeconds());

            Result<String> gitCommitTask = addResultFuture.get();
            if (gitCommitTask.isFail()) {
                throw new ServiceException("初始化模型库异常");
            }
            String commitHash = gitCommitTask.getData();

            // commit
            stopWatch.start("批量更新模型库模型的startCommitId");

            // 更新建立的commit的 commitHash信息
            ModelLibraryCommit updateCommit = new ModelLibraryCommit();
            updateCommit.setCommitHash(commitHash);
            updateCommit.setId(startCommitId);
            modelLibraryCommitMapper.updateById(updateCommit);

            // 在导入模型库后，自动创建一个版本，新建版本信息
            String initVersion = commitMsg;
            ModelLibraryVersion modelLibraryVersion = new ModelLibraryVersion();
            modelLibraryVersion.setName(initVersion);
            modelLibraryVersion.setDescribed(initVersion);
            modelLibraryVersion.setLibraryUniqueId(libraryUniqueId);
            modelLibraryVersion.setCommitId(startCommitId);
            modelLibraryVersion.setCommitHash(commitHash);
            modelLibraryVersionMapper.insert(modelLibraryVersion);

            stopWatch.stop();
            LOGGER.info("模型库批量更新数据完成, 耗时:{}", stopWatch.getLastTaskInfo().getTimeSeconds());

            LOGGER.info("模型库导入完成");
        } catch (Exception e) {
            if (Objects.nonNull(addResultFuture)) {
                try {
                    addResultFuture.get();
                    if (commitResult.get()) {
                        vcsService.rollBackLastCommit(localPath);
                    }
                } catch (Exception ignore) {
                }
            }
            throw e;
        } finally {
            LOGGER.info("删除所有临时目录");
            try {
                FileUtil.del(outputDir);
            } catch (Exception ignore) {
            }
        }
    }

    public static ParaModule getParaModule(Long libraryId, JSONObject modelJsonObject) {
        JSONObject tmpJsonObject = modelJsonObject.getJSONObject("paraModule");
        if (Objects.isNull(tmpJsonObject)) {
            log.error("无法从json中获取到模型信息，moduleJson:{}", modelJsonObject.toJSONString());
            throw new ServiceException("功能暂未实现");
        }
        // json中的paraModule
        ParaModule paraModule = JSON.toJavaObject(tmpJsonObject, ParaModule.class);
        paraModule.setLibraryId(libraryId);
        if (StringUtils.isEmpty(paraModule.getState())) {
            paraModule.setState(StateEnum.UNKNOWN.getMsg());
        }
        String uuid = UUID.fastUUID().toString(true);
        paraModule.setUuid(uuid);
        paraModule.setSourceVersionUuid(uuid);
        // 默认版本
        paraModule.setVersion("1.0.0");
        paraModule.setIsDeleted(ParaModuleIsDeletedEnum.NO.getCode());
        String side = paraModule.getSide();
        if (com.vire.code.utils.StringUtils.isNotBlank(side)) {
            paraModule.setSide(SideTypeEnum.getMsgByCode(side));
        } else {
            paraModule.setSide("");
        }

        return paraModule;
    }

    /**
     * 处理模型库中的体系文件和描述文件(平台模型元数据文件)
     *
     * @param modelLibraryDir 模型库的文件夹
     * @param libraryId       模型库ID
     * @param libraryUniqueId 模型库唯一ID
     * @param startCommitId   commitId
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<LibraryModelInfoImport> dealPlatformCategoryInfoAndDescriptionInModelLibraryDir(String modelLibraryDir, Long libraryId, String libraryUniqueId, Long startCommitId, Long previewId) {
        // 处理体系文件
        String systemFilePath = Paths.get(modelLibraryDir, GlobalConst.SYSTEM_FILE_PATH).toAbsolutePath().toString();
        if (!FileUtil.exist(systemFilePath)) {
            // 就直接使用当前的描述文件
        } else {
            // 删除旧的平台分类体系
            ModelCategoryForm updateCategory = new ModelCategoryForm();
            updateCategory.setIsDeleted(CommonConstants.TRUE);
            updateCategory.setEndCommitId(previewId);
            modelCategoryFormService.update(updateCategory, new LambdaQueryWrapper<ModelCategoryForm>()
                    .eq(ModelCategoryForm::getLibraryId, libraryId)
                    .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                    .like(ModelCategoryForm::getEnginePath, "实体模型.平台模型."));
            // 使用体系文件中的体系文件
            Map<String, Object> categoryDescriptionMap = YamUtil.readYaml(systemFilePath);
            modelCategoryFormService.saveSystemCategory(categoryDescriptionMap, libraryId, libraryUniqueId, startCommitId);
        }

        return getPlatformDescriptionInfoList(modelLibraryDir, libraryId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<LibraryModelInfoImport> dealPlatformCategoryInfoAndDescriptionInModelLibraryDirWhenImport(String modelLibraryDir, Long libraryId, String libraryUniqueId, Long startCommitId) {
        // 处理体系文件
        String systemFilePath = Paths.get(modelLibraryDir, GlobalConst.SYSTEM_FILE_PATH).toAbsolutePath().toString();
        if (!FileUtil.exist(systemFilePath)) {
            // 就直接使用当前的描述文件
        } else {
            // 只新增不存在的分类
            Map<String, Object> categoryDescriptionMap = YamUtil.readYaml(systemFilePath);
            modelCategoryFormService.saveSystemCategoryWhenImport(categoryDescriptionMap, libraryId, libraryUniqueId, startCommitId);
        }

        return getPlatformDescriptionInfoList(modelLibraryDir, libraryId);
    }


    /**
     * 模型库导出时，需要将当前最新的模型体系信息和分类信息，写回模型库目录
     *
     * @param modelLibraryDir 模型库的目录
     * @param libraryId       模型库ID
     * @param modelIds
     * @return
     */
    @Override
    public List<String> dealPlatformCategoryInfoAndDescriptionInModelLibraryDirWhenExport(String modelLibraryDir, Long libraryId, List<Long> modelIds) {
        List<String> files = new ArrayList<>();
        // 处理体系文件
        String systemFilePath = Paths.get(modelLibraryDir, GlobalConst.SYSTEM_FILE_PATH).toAbsolutePath().toString();
        if (FileUtil.exist(systemFilePath)) {
            // 就直接使用当前的描述文件
            FileUtil.del(systemFilePath);
        }

        // 查询平台的
        ModelCategoryForm platformCategory = modelCategoryFormService.findCategory(libraryId, null, GlobalConst.DEFAULT_PLATFORM_ENGINE, 1L);
        if (Objects.isNull(platformCategory)) {
            throw new ServiceException("未找到平台模型分类");
        }
        ModelTreeForm queryForm = new ModelTreeForm();
        queryForm.setFilterVisible(false);
        queryForm.setLibraryId(libraryId);
        queryForm.setFilterList(Collections.emptyList());
        queryForm.setTopId(platformCategory.getCategoryId());
        List<ModelCategoryFormTreeVo> modelCategoryFormTreeVos = modelCategoryFormService.modelCategoryTree(queryForm);
        Map<String, Object> map = new HashMap<>();
        constructMap(modelCategoryFormTreeVos, map);
        YamUtil.writeYaml(map, systemFilePath);

        files.add(systemFilePath);

        // 处理描述文件的导出
        String platformDescriptionFilePath = Paths.get(modelLibraryDir, GlobalConst.DESCRIPTION_FILE_PATH).toAbsolutePath().toString();
        if (FileUtil.exist(platformDescriptionFilePath)) {
            FileUtil.del(platformDescriptionFilePath);
        }
        List<ParaModule> list = paraModuleService.list(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .in(CollectionUtil.isNotEmpty(modelIds), ParaModule::getId, modelIds)
                .eq(ParaModule::getLibraryId, libraryId)
                .eq(ParaModule::getType, "platform"));
        if (CollectionUtil.isNotEmpty(list)) {
            List<LibraryModelInfoImport> data = list.stream().map(paraModule -> {
                LibraryModelInfoImport modelInfoImport = new LibraryModelInfoImport();
                modelInfoImport.setModule(paraModule.getModule());
                modelInfoImport.setDescribed(paraModule.getDescribed());
                modelInfoImport.setSimilarityTotal(paraModule.getSimilarityTotal());
                modelInfoImport.setState(paraModule.getState());
                modelInfoImport.setImage(paraModule.getResources2d());
                // 处理分类
                String classification = paraModule.getClassification();
                ModelLibraryUtil.dealClassification(modelInfoImport, classification);
                return modelInfoImport;
            }).collect(Collectors.toList());
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(platformDescriptionFilePath);
                org.springframework.core.io.Resource classPathResource = new ClassPathResource("templates/model_description_template.xlsx");
                ExcelUtil.exportDescriptionExcelNoConfig(fileOutputStream, data, classPathResource.getInputStream());
                files.add(platformDescriptionFilePath);
            } catch (Exception e) {
                log.error("生成描述文件异常", e);
                throw new ServiceException("生成描述文件异常");
            }
        }
        return files;
    }

    public void constructMap(List<ModelCategoryFormTreeVo> tmpList, Map<String, Object> map) {
        if (CollectionUtil.isEmpty(tmpList)) {
            return;
        }
        for (ModelCategoryFormTreeVo vo : tmpList) {
            String categoryName = vo.getName();
            ArrayList<ModelCategoryFormTreeVo> children = vo.getChildren();
            if (CollectionUtil.isEmpty(children)) {
                map.put(categoryName, null);
            } else {
                HashMap<String, Object> childMap = new HashMap<>();
                map.put(categoryName, childMap);
                constructMap(children, childMap);
            }
        }
    }

    public List<LibraryModelInfoImport> getPlatformDescriptionInfoList(String modelLibraryDir, Long libraryId) {
        // 处理平台描述文件
        String platformDescriptionFilePath = Paths.get(modelLibraryDir, GlobalConst.DESCRIPTION_FILE_PATH).toAbsolutePath().toString();
        if (!FileUtil.exist(platformDescriptionFilePath)) {

        } else {
            byte[] bytes = null;
            try {
                bytes = IOUtils.toByteArray(Files.newInputStream(Paths.get(platformDescriptionFilePath)));
            } catch (IOException e) {
                log.error("解析平台描述文件异常", e);
                throw new ServiceException("解析平台描述文件异常");
            }
            // 解析出来的模型基本信息列表
            List<LibraryModelInfoImport> infoList = ModelLibraryImportUtil.parseFromDescriptionExcel(new ByteArrayInputStream(bytes));
            if (CollectionUtil.isEmpty(infoList)) {
                return Collections.emptyList();
            } else {
                for (LibraryModelInfoImport info : infoList) {
                    String platformEnginePath = ModelCategoryEnum.ENTITY.getMsg() + "." + ModelCategoryEnum.MODEL.getMsg();
                    // 复制classification
                    info.setClassification(dealClassification(info, modelCategoryFormService.getShowClassification(platformEnginePath, libraryId)));
                }
                return infoList;
            }
        }

        return Collections.emptyList();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void supplementaryInfo(MultipartFile infoFile) throws Exception {
        // 对平台数据进行excel数据补充
        if (infoFile == null) {
            return;
        }
        BaseUtils.checkNotNull(infoFile, "上传的模型信息文件无效");
        String name = Objects.requireNonNull(infoFile.getOriginalFilename()).toLowerCase();
        BaseUtils.checkIsTrue(name.endsWith(".xls") || name.endsWith(".xlsx"), "仅支持xls和xlsx");

        byte[] bytes = IOUtils.toByteArray(infoFile.getInputStream());
        // 解析出来的模型基本信息列表
        List<LibraryModelInfoImport> infoList = ModelLibraryImportUtil.parseFromExcel(new ByteArrayInputStream(bytes));
        //补充信息到实体类
        supplementaryInfoByModuleName(infoList);
    }

    /**
     * 导出指定的模型信息至excel
     *
     * @param response
     */
    @Override
    public void exportModelInfo(HttpServletResponse response) {
        StopWatch stopWatch = new StopWatch();
        LOGGER.debug("模型信息查询开始");
        stopWatch.start();
        List<LibraryModelInfoImport> list = getModelBaseInfoFromDb();
        stopWatch.stop();
        LOGGER.debug("模型信息查询结束, 耗时:{}s", stopWatch.getTotalTimeSeconds());
        String fileName = "模型信息导出" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + ".xlsx";
        org.springframework.core.io.Resource classPathResource = new ClassPathResource("templates/model_library_info_template.xlsx");
        CommonUtil.setHeaderFileName(response, fileName);
        Map<String, String> sideSheetName = new HashMap<String, String>() {
            {
                put("红方", GlobalConst.IMPORT_LIBRARY_SHEET_NAME_HJ);
                put("蓝方", GlobalConst.IMPORT_LIBRARY_SHEET_NAME_LJ);
            }
        };
        try {
            Map<String, List<?>> data = new HashMap<>();
            Map<String, List<LibraryModelInfoImport>> tmp = list.stream()
                    .filter(a -> Objects.nonNull(sideSheetName.get(a.getSide())))
                    .collect(Collectors.groupingBy(a -> sideSheetName.get(a.getSide())));
            List<LibraryModelInfoImport> libraryModelInfoImports = tmp.get(GlobalConst.IMPORT_LIBRARY_SHEET_NAME_HJ);
            if (CollectionUtil.isEmpty(libraryModelInfoImports)) {
                data.put(GlobalConst.IMPORT_LIBRARY_SHEET_NAME_HJ, Collections.emptyList());
            } else {
                data.put(GlobalConst.IMPORT_LIBRARY_SHEET_NAME_HJ, libraryModelInfoImports);
            }

            libraryModelInfoImports = tmp.get(GlobalConst.IMPORT_LIBRARY_SHEET_NAME_LJ);
            if (CollectionUtil.isEmpty(libraryModelInfoImports)) {
                data.put(GlobalConst.IMPORT_LIBRARY_SHEET_NAME_LJ, Collections.emptyList());
            } else {
                data.put(GlobalConst.IMPORT_LIBRARY_SHEET_NAME_LJ, libraryModelInfoImports);
            }
            ExcelUtil.exportExcelNoConfig(response.getOutputStream(), data, classPathResource.getInputStream());
        } catch (Exception e) {
            LOGGER.error("导出模型配置信息excel异常", e);
            throw new ServiceException("导出模型配置信息失败");
        }
    }

    private List<LibraryModelInfoImport> getModelBaseInfoFromDb() {
        LambdaQueryWrapper<ModelMetaInfo> queryWrapper = new LambdaQueryWrapper<ModelMetaInfo>();
        List<ModelMetaInfo> list = modelMetaInfoService.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        List<String> moduleNames = list.stream().map(ModelMetaInfo::getModule).distinct().collect(Collectors.toList());
        Map<String, ModelMetaInfoVo> modelMetaInfoVoMap = modelMetaInfoService.infoMap(moduleNames);
        return list.stream().map(module -> {
            String moduleName = module.getModule();
            LibraryModelInfoImport info = paraModuleConvert.toInfoImport(module);

            // module:image->info->image
            ModelMetaInfoVo modelMetaInfoVo = modelMetaInfoVoMap.get(moduleName);
            if (Objects.nonNull(modelMetaInfoVo)) {
                info.setImage(modelMetaInfoVo.getImageResourceFileName());
                info.setThreeDimension(modelMetaInfoVo.getThreeResourceFileName());
            }
            return info;
        }).collect(Collectors.toList());
    }

    /**
     * 通过模型名称补充信息
     */
    private void supplementaryInfoByModuleName(List<LibraryModelInfoImport> infoList)
            throws ExecutionException, InterruptedException {
        int maxNumber = 1000;
        int i = 0;
        int index = 0;
        List<LibraryModelInfoImport> tmpList = new ArrayList<>(maxNumber);
        List<Future<?>> result = new ArrayList<>();
        // 分批处理
        while (index < infoList.size()) {
            LibraryModelInfoImport libraryModelInfoImport = infoList.get(index);
            if (i == maxNumber) {
                // 切分任务
                Future<?> future = taskExecutor.submit(new UpdateModuleBaseInfo(tmpList, paraModuleConvert, modelMetaInfoService, modelCategoryFormService, LoginUtil.currentUserId()));
                result.add(future);
                tmpList = new ArrayList<>();
                i = 0;
            } else {
                tmpList.add(libraryModelInfoImport);
                i++;
                index++;
            }
        }
        if (CollectionUtil.isNotEmpty(tmpList)) {
            Future<?> future = taskExecutor.submit(new UpdateModuleBaseInfo(tmpList, paraModuleConvert, modelMetaInfoService, modelCategoryFormService, LoginUtil.currentUserId()));
            result.add(future);
            tmpList = null;
        }

        // 主线程等待任务线程结束
        for (Future<?> future : result) {
            future.get();
        }
    }

    /**
     * 更新模型元数据信息任务
     */
    private static class UpdateModuleBaseInfo implements Runnable {
        private final List<LibraryModelInfoImport> infoList;

        private final IParaModuleConvert paraModuleConvert;

        private final IModelMetaInfoService modelMetaInfoService;

        private final IModelCategoryFormService modelCategoryFormService;

        private final Long userId;

        public UpdateModuleBaseInfo(List<LibraryModelInfoImport> infoList,
                                    IParaModuleConvert paraModuleConvert,
                                    IModelMetaInfoService modelMetaInfoService,
                                    IModelCategoryFormService modelCategoryFormService,
                                    Long userId) {
            this.infoList = infoList;
            this.paraModuleConvert = paraModuleConvert;
            this.modelMetaInfoService = modelMetaInfoService;
            this.modelCategoryFormService = modelCategoryFormService;
            this.userId = userId;
        }

        @Override
        public void run() {
            // 包含所有的模型基本信息数据, 用moduleName做区分
            Map<String, LibraryModelInfoImport> importMap = CommonUtil.toMap(infoList, LibraryModelInfoImport::getModule);
            Set<String> moduleNameList = importMap.keySet();
            Map<String, ModelMetaInfo> moduleNameToIdMap = modelMetaInfoService.list(new LambdaQueryWrapper<ModelMetaInfo>()
                            .select(ModelMetaInfo::getModule)
                            .in(ModelMetaInfo::getModule, moduleNameList))
                    .stream().collect(Collectors.toMap(ModelMetaInfo::getModule, a -> a, (a1, a2) -> a2));
            List<ModelMetaInfo> addList = new ArrayList<>();
            List<ModelMetaInfo> updateList = new ArrayList<>();
            infoList.forEach(info -> {
                ModelMetaInfo modelMetaInfo = paraModuleConvert.toModelMeta(info);
                String module = info.getModule();
                // 对分类做处理, 从模型导入的时候，默认平台模型
                String platformEnginePath = ModelCategoryEnum.ENTITY.getMsg() + "." + ModelCategoryEnum.MODEL.getMsg();
                dealClassification(info, modelMetaInfo, modelCategoryFormService.getShowClassification(platformEnginePath, null));

                // 封面(image)、3D模型(resource3d)
                String image = info.getImage();
                if (StringUtils.isNotBlank(image)) {
                    modelMetaInfo.setImageResource(image);
                }
                String threeD = info.getThreeDimension();
                if (StringUtils.isNotBlank(threeD)) {
                    modelMetaInfo.setThreeResource(threeD);
                }
                // 模型ID
                ModelMetaInfo modelMetaInfoInDb = moduleNameToIdMap.get(module);
                if (Objects.nonNull(modelMetaInfoInDb)) {
                    modelMetaInfo.setUpdatedBy(userId);
                    updateList.add(modelMetaInfo);
                } else {
                    // 补充操作人
                    modelMetaInfo.setCreatedBy(userId);
                    modelMetaInfo.setUpdatedBy(userId);
                    addList.add(modelMetaInfo);
                }
            });
            if (CollectionUtil.isNotEmpty(addList)) {
                modelMetaInfoService.saveBatch(addList);
            }
            if (CollectionUtil.isNotEmpty(updateList)) {
                modelMetaInfoService.updateBatchById(updateList);
            }
        }
    }

    public static void dealClassification(LibraryModelInfoImport info, ModelMetaInfo modelMetaInfo, String platformShowPath) {
        String modelClassification = info.getModelClassification();
        String modelTypeFir = info.getModelTypeFir();
        String modelTypeSec = info.getModelTypeSec();
        // 处理完整路径分类
        StringBuilder builder = new StringBuilder();
        // 这里元数据导入的时候使用的是界面分类
        // 通过platformEnginePath找寻显示用的分类
        builder.append(platformShowPath);

        // 将modelClassification modelTypeFir modelTypeSec入列表
        List<String> modelC = new ArrayList<>();
        if (StringUtils.isNotBlank(modelClassification)) {
            modelC.add(modelClassification);
        }
        if (StringUtils.isNotBlank(modelTypeFir) && !modelC.contains(modelTypeFir)) {
            modelC.add(modelTypeFir);
        }
        if (StringUtils.isNotBlank(modelTypeSec) && !modelC.contains(modelTypeSec)) {
            modelC.add(modelTypeSec);
        }
        for (String c : modelC) {
            builder.append(".").append(c);
        }
        modelMetaInfo.setClassification(builder.toString());
    }

    public static String dealClassification(LibraryModelInfoImport info, String platformShowPath) {
        String modelClassification = info.getModelClassification();
        String modelTypeFir = info.getModelTypeFir();
        String modelTypeSec = info.getModelTypeSec();
        // 处理完整路径分类
        StringBuilder builder = new StringBuilder();
        // 这里元数据导入的时候使用的是界面分类
        // 通过platformEnginePath找寻显示用的分类
        builder.append(platformShowPath);

        // 将modelClassification modelTypeFir modelTypeSec入列表
        List<String> modelC = new ArrayList<>();
        if (StringUtils.isNotBlank(modelClassification)) {
            modelC.add(modelClassification);
        }
        if (StringUtils.isNotBlank(modelTypeFir) && !modelC.contains(modelTypeFir)) {
            modelC.add(modelTypeFir);
        }
        if (StringUtils.isNotBlank(modelTypeSec) && !modelC.contains(modelTypeSec)) {
            modelC.add(modelTypeSec);
        }
        for (String c : modelC) {
            builder.append(".").append(c);
        }
        return builder.toString();
    }

    /**
     * 新建/更新模型库
     *
     * @param addModelLibrary
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public synchronized ModelLibrary save(ParaSaveModelLibrary addModelLibrary) {
        String name = addModelLibrary.getName();
        Integer isCommon = addModelLibrary.getCommon();
        boolean common = CommonConstants.TRUE.equals(isCommon);

        if (StringUtils.isEmpty(name)) {
            // 模型中文名不存在，则使用英文名
            addModelLibrary.setName(addModelLibrary.getNameEn());
        }
        LambdaQueryChainWrapper<ModelLibrary> showNameWrapper = lambdaQuery()
                .eq(ModelLibrary::getName, addModelLibrary.getName())
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .eq(ModelLibrary::getIsCommon, isCommon);
        LambdaQueryChainWrapper<ModelLibrary> nameEnWrapper = lambdaQuery()
                .eq(ModelLibrary::getNameEn, addModelLibrary.getNameEn())
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .eq(ModelLibrary::getIsCommon, isCommon);
        if (!common) {
            // 非公共的模型库增加用户名区分
            showNameWrapper.eq(ModelLibrary::getCreatedBy, LoginUtil.currentUserId());
            nameEnWrapper.eq(ModelLibrary::getCreatedBy, LoginUtil.currentUserId());
        }
        if (addModelLibrary.getId() != null) {
            Long libraryId = addModelLibrary.getId();
            showNameWrapper.ne(ModelLibrary::getId, libraryId);
            nameEnWrapper.ne(ModelLibrary::getId, libraryId);
        }
        if (showNameWrapper.count() > 0) {
            throw new ServiceException("模型库名称重复");
        }
        if (nameEnWrapper.count() > 0) {
            throw new ServiceException("模型库英文名称重复");
        }

        if (addModelLibrary.getId() != null) {
            // 更新逻辑
            Long libraryId = addModelLibrary.getId();

            //修改
            ModelLibrary old = getById(libraryId);
            if (old == null) {
                throw new ServiceException("修改的模型库不存在");
            }

            String libraryUniqueId = old.getUniqueId();
            Long previewId = lastCommitId(libraryUniqueId);

            // 2、新建commit
            String commitMsg = "修改模型库名称";
            ModelLibraryCommit commit = addCommit(libraryUniqueId, commitMsg);
            Long commitId = commit.getId();

            // 1、归档旧模型库基本信息
            ModelLibrary artifactLibrary = BeanUtil.copyProperties(old, ModelLibrary.class);
            artifactLibrary.setEndCommitId(previewId);
            artifactLibrary.setId(null);
            artifactLibrary.setIsDelete(CommonConstants.TRUE);
            save(artifactLibrary);

            // 3、更新模型库信息
            ModelLibrary library = BeanUtil.copyProperties(addModelLibrary, ModelLibrary.class);
            library.setStartCommitId(commitId);
            updateById(library);
            return library;
        }

        String uniqueId = UUID.fastUUID().toString(true);

        // 创建远程仓库 uniqueId
        vcsService.createRemoteRepository(uniqueId);

        // 新建一个空目录作为项目库本地目录
        String nameEn = addModelLibrary.getNameEn();
        String outputDir = LocalCacheUtil.obtainModelLibraryCacheRandomPath();
        String libraryRootPath = Paths.get(outputDir, nameEn).toAbsolutePath().toString();
        // hashCommit为Git仓库的一次空提交
        String hashCommit = vcsService.init(uniqueId, libraryRootPath);

        Long commitId = -1L;

        // 建立模型库
        ModelLibrary library = BeanUtil.copyProperties(addModelLibrary, ModelLibrary.class);
        library.setIsCommon(isCommon);
        library.setUniqueId(uniqueId);
        library.setStartCommitId(commitId);
        library.setLocalPath(libraryRootPath);
        save(library);

        // 初始化模型库里的分类体系
        modelCategoryFormService.initModelCategory(library.getId(), library.getUniqueId(), commitId);

        // 如果是远程模型库，需要进行同步
        if (CommonConstants.TRUE.equals(library.getIsRemote())) {
            try {
                log.debug("新建模型库, 拉取远程模型库开始, libraryId:{}", library);
                syncRemoteLibrary(library.getId());
                log.debug("新建模型库, 拉取远程模型库结束, libraryId:{}", library);
            } catch (Exception e) {
                log.error("同步远程模型库发生错误", e);
                throw new ServiceException("同步远程模型库发生错误");
            } finally {
                endSyncing(library.getId());
            }
        }

        return library;
    }

    @Override
    public void manualSyncRemote(Long libraryId) {
        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library) || CommonConstants.TRUE.equals(library.getIsDelete())) {
            throw new ServiceException("未找到模型库");
        }
        if (CommonConstants.FALSE.equals(library.getIsRemote())) {
            throw new ServiceException("非远程模型库，不能进行同步操作");
        }

        SyncRemoteRepositoryManager.execLock(SyncRemoteRepositoryTypeEnum.MODEL_LIBRARY.name(), libraryId, this::startSyncingThrowing);
        try {
            IModelLibraryService bean = SpringContextUtils.getBean(IModelLibraryService.class);
            bean.syncRemoteLibrary(libraryId);
        } catch (Exception e) {
            log.error("同步远程模型库异常", e);
            throw new ServiceException("同步远程模型库失败");
        } finally {
            this.endSyncing(libraryId);
        }
    }

    @Override
    public ModelLibraryVersionAggVo versionHistory(Long libraryId) {
        ModelLibraryVersionAggVo modelLibraryVersionAggVo = new ModelLibraryVersionAggVo();
        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library)) {
            throw new ServiceException("模型库不存在");
        }
        String libraryUniqueId = library.getUniqueId();
        List<ModelLibraryVersionVo> data = modelLibraryVersionMapper.selectList(new LambdaQueryWrapper<ModelLibraryVersion>()
                        .eq(ModelLibraryVersion::getLibraryUniqueId, libraryUniqueId)
                        .orderByDesc(ModelLibraryVersion::getId)).stream()
                .map(a -> BeanUtil.copyProperties(a, ModelLibraryVersionVo.class)).collect(Collectors.toList());
        List<Long> userIds = data.stream().map(ModelLibraryVersionVo::getCreatedBy).distinct().collect(Collectors.toList());
        Map<Long, String> userMap = ResultHandleUtil.handle(() -> userFeign.userNameMap(userIds), "获取用户信息失败");
        data.forEach(a -> {
            Long createdId = a.getCreatedBy();
            String userName = userMap.get(createdId);
            if (StringUtils.isNotBlank(userName)) {
                a.setCreatedName(userName);
            }
        });

        modelLibraryVersionAggVo.setData(data);

        LambdaQueryWrapper<ModelLibraryCommit> queryWrapper = new LambdaQueryWrapper<ModelLibraryCommit>()
                .eq(ModelLibraryCommit::getLibraryUniqueId, libraryUniqueId);
        if (CollectionUtil.isNotEmpty(data)) {
            queryWrapper.gt(ModelLibraryCommit::getId, data.get(0).getCommitId());
        }

        Integer count = modelLibraryCommitMapper.selectCount(queryWrapper);
        modelLibraryVersionAggVo.setCount(count);
        return modelLibraryVersionAggVo;
    }

    @Override
    public ModelLibraryVersionAggVo versionHistoryOfModel(Long libraryId, Long modelId) {
        ModelLibrary library = modelLibraryMapper.selectById(libraryId);
        if (library == null) {
            throw new ServiceException("模型库不存在");
        }

        ParaModuleJson moduleJson = paraModuleJsonService.getByModuleId(modelId);
        if (moduleJson == null) {
            throw new ServiceException("模型配置不存在");
        }

        String sourceFile = getModelSourceFile(moduleJson);
        String libraryUniqueId = library.getUniqueId();
        String localPath = library.getLocalPath();

        List<ModelLibraryVersionVo> versions = getLibraryVersions(libraryUniqueId);
        List<ModelLibraryVersionVo> filteredVersions = versions.stream().filter(v ->
                vcsService.existInCommit(localPath, v.getCommitHash(), sourceFile)
        ).collect(Collectors.toList());

        ModelLibraryVersionAggVo modelLibraryVersionAggVo = new ModelLibraryVersionAggVo();
        modelLibraryVersionAggVo.setData(filteredVersions);
        return modelLibraryVersionAggVo;
    }

    private List<ModelLibraryVersionVo> getLibraryVersions(String libraryUniqueId) {
        List<ModelLibraryVersionVo> versions = modelLibraryVersionMapper.selectList(new LambdaQueryWrapper<ModelLibraryVersion>()
                        .eq(ModelLibraryVersion::getLibraryUniqueId, libraryUniqueId)
                        .orderByDesc(ModelLibraryVersion::getId)).stream()
                .map(a -> BeanUtil.copyProperties(a, ModelLibraryVersionVo.class)).collect(Collectors.toList());
        List<Long> userIds = versions.stream().map(ModelLibraryVersionVo::getCreatedBy).distinct().collect(Collectors.toList());
        Map<Long, String> userMap = ResultHandleUtil.handle(() -> userFeign.userNameMap(userIds), "获取用户信息失败");
        versions.forEach(a -> {
            Long createdId = a.getCreatedBy();
            String userName = userMap.get(createdId);
            if (StringUtils.isNotBlank(userName)) {
                a.setCreatedName(userName);
            }
        });
        return versions;
    }

    private String getModelSourceFile(ParaModuleJson moduleJson) {
        String sourceFile = null;
        String detail = moduleJson.getDetail();
        if (!StringUtils.isBlank(detail)) {
            JsonNode rootNode = JsonObjectUtil.readTree(moduleJson.getDetail());
            JsonNode paraModuleNode = rootNode.get("paraModule");
            if (paraModuleNode != null) {
                JsonNode sourceFileNode = paraModuleNode.get("sourceFile");
                if (sourceFileNode != null) {
                    sourceFile = sourceFileNode.asText();
                }
            }
        }
        if (sourceFile == null) {
            throw new ServiceException("源文件为空");
        }
        return sourceFile;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void releaseVersion(ReleaseVersionAddForm addForm) {
        ModelLibrary library = getById(addForm.getLibraryId());
        if (Objects.isNull(library)) {
            throw new ServiceException("模型库不存在");
        }
        String libraryUniqueId = library.getUniqueId();
        Long previewId = lastCommitId(libraryUniqueId);

        Integer count = modelLibraryVersionMapper.selectCount(Wrappers.<ModelLibraryVersion>lambdaQuery()
                .eq(ModelLibraryVersion::getLibraryUniqueId, libraryUniqueId)
                .eq(ModelLibraryVersion::getName, addForm.getName())
        );
        if (count > 0) {
            throw new ServiceException("版本号不可重复");
        }


        ModelLibraryCommit hashCommit = lastCommitWithCommitHash(libraryUniqueId);
        String commitHash = null;
        if (Objects.nonNull(hashCommit)) {
            commitHash = hashCommit.getCommitHash();
        } else {
            // 从仓库里获取到最新的commitHash
            String localPath = getModuleLibraryLocalPath(library.getId());
            commitHash = vcsService.currentHeadCommitHash(localPath);
        }

        ModelLibraryVersion lastVersion = lastVersion(libraryUniqueId);

        ModelLibraryVersion modelLibraryVersion = new ModelLibraryVersion();
        modelLibraryVersion.setName(addForm.getName());
        modelLibraryVersion.setDescribed(addForm.getDescribed());
        modelLibraryVersion.setLibraryUniqueId(libraryUniqueId);
        modelLibraryVersion.setCommitId(previewId);
        modelLibraryVersion.setCommitHash(commitHash);
        modelLibraryVersionMapper.insert(modelLibraryVersion);


        try {
            dumpData(library.getId());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // 更新想定的数据
        updateScenarioLibraryLink(library.getId(), Objects.nonNull(lastVersion) ? lastVersion.getId() : null, modelLibraryVersion.getId());
    }

    private void dumpData(long libraryId) throws IOException {
        String localPath = getModuleLibraryLocalPath(libraryId);

        Path dumpPath = Paths.get(localPath, "dump");
        if (!Files.exists(dumpPath)) {
            Files.createDirectory(dumpPath);
        }

        dumpTable(() -> paraModuleMapper.selectList(Wrappers.emptyWrapper()),
                dumpPath.normalize().toAbsolutePath().toString(),
                "EP_PARA_MODULE");

        dumpTable(() -> paraModuleJsonMapper.selectList(Wrappers.emptyWrapper()),
                dumpPath.normalize().toAbsolutePath().toString(),
                "EP_PARA_MODULE_JSON");
    }

    private void restoreData(long libraryId) throws IOException {
        String localPath = getModuleLibraryLocalPath(libraryId);

        Path dumpPath = Paths.get(localPath, "dump");
        if (!Files.exists(dumpPath)) {
            return;
        }

        paraModuleMapper.delete(Wrappers.emptyWrapper());
        restoreTable((Consumer<List<ParaModule>>) objs -> paraModuleService.saveBatch(objs),
                dumpPath.normalize().toAbsolutePath().toString(), "EP_PARA_MODULE");

        paraModuleJsonMapper.delete(Wrappers.emptyWrapper());
        restoreTable((Consumer<List<ParaModuleJson>>) objs -> paraModuleJsonService.saveBatch(objs),
                dumpPath.normalize().toAbsolutePath().toString(), "EP_PARA_MODULE_JSON");

    }

    private <T> void dumpTable(Supplier<T> supplier, String parentPath, String tableName) throws IOException {
        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        Path paraModulePath = Paths.get(parentPath, tableName + ".json");
        if (!Files.exists(paraModulePath)) {
            Files.createFile(paraModulePath);
        }
        mapper.writeValue(paraModulePath.toFile(), supplier.get());
    }

    private <T> void restoreTable(Consumer<List<T>> consumer, String parentPath, String tableName) throws IOException {
        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        Path paraModulePath = Paths.get(parentPath, tableName + ".json");
        if (!Files.exists(paraModulePath)) {
            return;
        }
        List<T> data = mapper.readValue(paraModulePath.toFile(), new TypeReference<List<T>>() {
        });
        consumer.accept(data);
    }

    /**
     * 更新想定的关联模型库
     *
     * @param libraryId
     * @param versionId
     */
    private void updateScenarioLibraryLink(Long libraryId, Long oldVersionId, Long versionId) {
        ScenarioLibraryLink scenarioLibraryLink = new ScenarioLibraryLink();
        scenarioLibraryLink.setLibraryVersionId(versionId);
        scenarioLibraryLinkMapper.update(scenarioLibraryLink, new LambdaQueryWrapper<ScenarioLibraryLink>()
                .eq(ScenarioLibraryLink::getLibraryId, libraryId)
                .eq(Objects.nonNull(oldVersionId), ScenarioLibraryLink::getLibraryVersionId, oldVersionId));
    }

    /**
     * 回退版本
     *
     * @param addForm
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetVersion(ResetVersionAddForm addForm) {
        Long targetVersionId = addForm.getTargetVersionId();
        Long libraryId = addForm.getLibraryId();
        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library) || CommonConstants.TRUE.equals(library.getIsDelete())) {
            throw new ServiceException("模型库不存在");
        }
        String localPath = getModuleLibraryLocalPath(libraryId);
        String libraryUniqueId = library.getUniqueId();

        ModelLibraryVersion lastVersion = lastVersion(libraryUniqueId);

        List<ModelLibraryVersion> versions = modelLibraryVersionMapper.selectList(new LambdaQueryWrapper<ModelLibraryVersion>()
                .eq(ModelLibraryVersion::getLibraryUniqueId, libraryUniqueId)
                .eq(ModelLibraryVersion::getId, targetVersionId));
        if (CollectionUtil.isEmpty(versions)) {
            throw new ServiceException("版本不存在");
        }
        ModelLibraryVersion version = versions.get(0);
        // 需要回退至的提交ID
        Long targetCommitId = version.getCommitId();
        // 开始查找
        ModelLibrary oldLibrary = this.baseMapper.findLibrary(libraryUniqueId, targetCommitId);
        String name = oldLibrary.getName();
        Integer isCommon = library.getIsCommon();
        // 检查是否重名
        LambdaQueryWrapper<ModelLibrary> queryWrapper = new LambdaQueryWrapper<ModelLibrary>()
                .eq(ModelLibrary::getName, name)
                .ne(ModelLibrary::getId, libraryId)
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .eq(ModelLibrary::getIsCommon, isCommon);
        if (!CommonConstants.TRUE.equals(isCommon)) {
            queryWrapper.eq(ModelLibrary::getCreatedBy, LoginUtil.currentUserId());
        }
        if (count(queryWrapper) > 0) {
            throw new ServiceException("回退版本后模型库名称存在冲突，不允许回退");
        }

        // 删除在targetCommitId只有的数据
        deleteAfterTargetCommit(libraryUniqueId, targetCommitId);
        // 将包含指定targetCommitId的数据置为可用
        this.baseMapper.updateAllEndCommitId(libraryUniqueId, targetCommitId);

        // 移除多余的版本(移除大于目标版本的数据)
        modelLibraryVersionMapper.delete(new LambdaQueryWrapper<ModelLibraryVersion>().eq(ModelLibraryVersion::getLibraryUniqueId, libraryUniqueId).gt(ModelLibraryVersion::getId, targetVersionId));

        // 将libraryId modelId刷新正确
        refreshBusinessId(oldLibrary.getId(), libraryUniqueId);

        // 将VCS进行版本回退
        vcsService.reset(localPath, version.getCommitHash());

        // 更新想定的数据
        updateScenarioLibraryLink(libraryId, Objects.nonNull(lastVersion) ? lastVersion.getId() : null, targetVersionId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void rollbackOfModel(ModelRollbackRequest request) {
        Long modelId = request.getModelId();

        ParaModule module = paraModuleService.getById(modelId);
        if (module == null) {
            throw new ServiceException("模型不存在");
        }

        ParaModuleJson moduleJson = paraModuleJsonService.getByModuleId(modelId);
        if (moduleJson == null) {
            throw new ServiceException("模型配置不存在");
        }

        ModelLibraryCommit targetCommit = modelLibraryCommitMapper.selectOne(new LambdaQueryWrapper<ModelLibraryCommit>()
                .eq(ModelLibraryCommit::getCommitHash, request.getCommitHash())
        );

        ParaModule targetModule = paraModuleService.getOne(
                Wrappers.<ParaModule>lambdaQuery()
                        .eq(ParaModule::getUniqueId, module.getUniqueId())
                        .le(ParaModule::getStartCommitId, targetCommit.getId()).
                        orderByAsc(ParaModule::getStartCommitId).last("limit 1")
        );

        ParaModuleJson targetModuleJson = paraModuleJsonService.getOne(
                Wrappers.<ParaModuleJson>lambdaQuery()
                        .eq(ParaModuleJson::getModelUniqueId, module.getUniqueId())
                        .le(ParaModuleJson::getStartCommitId, targetCommit.getId()).
                        orderByAsc(ParaModuleJson::getStartCommitId).last("limit 1")
        );

        Long lastCommitId = lastCommitId(module.getLibraryUniqueId());
        ModelLibrary library = baseMapper.selectById(module.getLibraryId());

        String commitMsg = "回退模型【" + module.getModule() + "】";
        ModelLibraryCommit commit = addCommit(library.getUniqueId(), commitMsg);
        Long commitId = commit.getId();

        // 更新 module
        module.setId(null);
        module.setEndCommitId(lastCommitId);
        module.setIsDeleted(ParaModuleIsDeletedEnum.YES.getCode());
        paraModuleService.save(module);

        ParaModule newModule = new ParaModule();
        BeanUtils.copyProperties(targetModule, newModule);
        newModule.setIsDeleted(ParaModuleIsDeletedEnum.NO.getCode());
        newModule.setStartCommitId(commitId);
        newModule.setEndCommitId(null);
        paraModuleService.updateById(module);

        // 更新 moduleJson
        moduleJson.setId(null);
        moduleJson.setModuleId(module.getId());
        moduleJson.setEndCommitId(lastCommitId);
        moduleJson.setIsDeleted(CommonConstants.TRUE);
        paraModuleJsonService.save(moduleJson);

        ParaModuleJson newModuleJson = new ParaModuleJson();
        BeanUtils.copyProperties(targetModuleJson, newModuleJson);
        newModuleJson.setIsDeleted(CommonConstants.FALSE);
        newModuleJson.setStartCommitId(commitId);
        newModuleJson.setEndCommitId(null);
        paraModuleJsonService.updateById(newModuleJson);

        String sourceFile = getModelSourceFile(moduleJson);
        vcsService.rollbackSingleFile(library.getLocalPath(), request.getCommitHash(), sourceFile);

        syncLocalToVcsServer(library.getId(), commitId, commitMsg);
    }

    private void deleteAfterTargetCommit(String libraryUniqueId, Long targetCommitId) {
        remove(new LambdaQueryWrapper<ModelLibrary>().eq(ModelLibrary::getUniqueId, libraryUniqueId).gt(ModelLibrary::getStartCommitId, targetCommitId));
        paraModuleService.remove(new LambdaQueryWrapper<ParaModule>().eq(ParaModule::getLibraryUniqueId, libraryUniqueId).gt(ParaModule::getStartCommitId, targetCommitId));
        paraModuleJsonService.remove(new LambdaQueryWrapper<ParaModuleJson>().eq(ParaModuleJson::getLibraryUniqueId, libraryUniqueId).gt(ParaModuleJson::getStartCommitId, targetCommitId));
        behaviorProcessorMapService.remove(new LambdaQueryWrapper<BehaviorProcessorMap>().eq(BehaviorProcessorMap::getLibraryUniqueId, libraryUniqueId).gt(BehaviorProcessorMap::getStartCommitId, targetCommitId));
        behaviorNodeService.remove(new LambdaQueryWrapper<BehaviorNode>().eq(BehaviorNode::getLibraryUniqueId, libraryUniqueId).gt(BehaviorNode::getStartCommitId, targetCommitId));
        modelCategoryFormService.remove(new LambdaQueryWrapper<ModelCategoryForm>().eq(ModelCategoryForm::getLibraryUniqueId, libraryUniqueId).gt(ModelCategoryForm::getStartCommitId, targetCommitId));
        modelLiteratureMapService.remove(new LambdaQueryWrapper<ModelLiteratureMap>().eq(ModelLiteratureMap::getLibraryUniqueId, libraryUniqueId).gt(ModelLiteratureMap::getStartCommitId, targetCommitId));

        modelLibraryCommitMapper.delete(new LambdaQueryWrapper<ModelLibraryCommit>().eq(ModelLibraryCommit::getLibraryUniqueId, libraryUniqueId).gt(ModelLibraryCommit::getId, targetCommitId));
    }

    /**
     * 将当前有效的数据，业务ID刷正确
     *
     * @param targetLibraryId
     * @param libraryUniqueId
     */
    private void refreshBusinessId(Long targetLibraryId, String libraryUniqueId) {
        List<ParaModule> moduleList = paraModuleService.list(new LambdaQueryWrapper<ParaModule>()
                .select(ParaModule::getId, ParaModule::getUniqueId)
                .eq(ParaModule::getLibraryUniqueId, libraryUniqueId)
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode()));
        Map<String, Long> modelMap = moduleList.stream().collect(Collectors.toMap(ParaModule::getUniqueId, ParaModule::getId));
        // 更新模型基本数据
        Collection<Long> modelIds = modelMap.values();
        if (CollectionUtil.isNotEmpty(modelIds)) {
            ParaModule update = new ParaModule();
            update.setLibraryId(targetLibraryId);
            paraModuleService.update(update, new LambdaUpdateWrapper<ParaModule>().in(ParaModule::getId, modelIds));
        }
        moduleList = null; // help gc

        // 更新模型JSON数据
        List<ParaModuleJson> jsonList = paraModuleJsonService.list(new LambdaQueryWrapper<ParaModuleJson>()
                .select(ParaModuleJson::getId, ParaModuleJson::getModelUniqueId)
                .eq(ParaModuleJson::getLibraryUniqueId, libraryUniqueId)
                .eq(ParaModuleJson::getIsDeleted, CommonConstants.FALSE));
        jsonList.forEach(json -> {
            String modelUniqueId = json.getModelUniqueId();
            Long modelId = modelMap.get(modelUniqueId);
            json.setModuleId(modelId);
        });
        paraModuleJsonService.updateBatchById(jsonList);
        jsonList = null; // help gc

        List<BehaviorProcessorMap> behaviorProcessorMapList = behaviorProcessorMapService.list(new LambdaQueryWrapper<BehaviorProcessorMap>()
                .select(BehaviorProcessorMap::getId, BehaviorProcessorMap::getModelUniqueId)
                .eq(BehaviorProcessorMap::getLibraryUniqueId, libraryUniqueId).eq(BehaviorProcessorMap::getIsDeleted, CommonConstants.FALSE));
        behaviorProcessorMapList.forEach(json -> {
            String modelUniqueId = json.getModelUniqueId();
            Long modelId = modelMap.get(modelUniqueId);
            json.setProcessorId(modelId);
            json.setLibraryId(targetLibraryId);
        });
        behaviorProcessorMapService.updateBatchById(behaviorProcessorMapList);
        behaviorProcessorMapList = null;

        List<BehaviorNode> behaviorNodeList = behaviorNodeService.list(new LambdaQueryWrapper<BehaviorNode>().select(BehaviorNode::getId)
                .eq(BehaviorNode::getLibraryUniqueId, libraryUniqueId).eq(BehaviorNode::getIsDeleted, CommonConstants.FALSE));
        behaviorNodeList.forEach(json -> {
            json.setLibraryId(targetLibraryId);
        });
        behaviorNodeService.updateBatchById(behaviorNodeList);
        behaviorNodeList = null;

        List<ModelCategoryForm> modelCategoryFormList = modelCategoryFormService.list(new LambdaQueryWrapper<ModelCategoryForm>().select(ModelCategoryForm::getCategoryId)
                .eq(ModelCategoryForm::getLibraryUniqueId, libraryUniqueId).eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE));
        modelCategoryFormList.forEach(json -> {
            json.setLibraryId(targetLibraryId);
        });
        modelCategoryFormService.updateBatchById(modelCategoryFormList);
        modelCategoryFormList = null;

        List<ModelLiteratureMap> modelLiteratureMapList = modelLiteratureMapService.list(new LambdaQueryWrapper<ModelLiteratureMap>().select(ModelLiteratureMap::getId, ModelLiteratureMap::getModelUniqueId)
                .eq(ModelLiteratureMap::getLibraryUniqueId, libraryUniqueId).eq(ModelLiteratureMap::getIsDeleted, CommonConstants.FALSE));
        modelLiteratureMapList.forEach(json -> {
            String modelUniqueId = json.getModelUniqueId();
            Long modelId = modelMap.get(modelUniqueId);
            json.setModelId(modelId);
        });
        modelLiteratureMapService.updateBatchById(modelLiteratureMapList);
        modelLiteratureMapList = null;
    }

    /**
     * 复制一个模型库
     *
     * @param addForm
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(CopyAddForm addForm) {
        Long originLibraryId = addForm.getOriginLibraryId();
        Long targetVersionId = addForm.getTargetVersionId();
        ModelLibrary originLibrary = getById(originLibraryId);
        if (Objects.isNull(originLibrary) || CommonConstants.TRUE.equals(originLibrary.getIsDelete())) {
            throw new ServiceException("模型库不存在");
        }
        String originLocalPath = getModuleLibraryLocalPath(originLibraryId);
        String originLibraryUniqueId = originLibrary.getUniqueId();
        List<ModelLibraryVersion> versions = modelLibraryVersionMapper.selectList(new LambdaQueryWrapper<ModelLibraryVersion>()
                .eq(ModelLibraryVersion::getLibraryUniqueId, originLibraryUniqueId)
                .eq(ModelLibraryVersion::getId, targetVersionId));
        if (CollectionUtil.isEmpty(versions)) {
            throw new ServiceException("版本不存在");
        }
        ModelLibraryVersion version = versions.get(0);
        // 需要回退至的提交ID
        Long originTargetCommitId = version.getCommitId();
        String originCommitHash = version.getCommitHash();

        String name = addForm.getName();
        Integer isCommon = addForm.getCommon();
        boolean common = CommonConstants.TRUE.equals(isCommon);
        if (StringUtils.isEmpty(name)) {
            // 模型中文名不存在，则使用英文名
            addForm.setName(addForm.getNameEn());
        }

        LambdaQueryChainWrapper<ModelLibrary> showNameWrapper = lambdaQuery()
                .eq(ModelLibrary::getName, addForm.getName())
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .eq(ModelLibrary::getIsCommon, isCommon);
        LambdaQueryChainWrapper<ModelLibrary> nameEnWrapper = lambdaQuery()
                .eq(ModelLibrary::getNameEn, addForm.getNameEn())
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .eq(ModelLibrary::getIsCommon, isCommon);
        if (!common) {
            // 非公共的模型库增加用户名区分
            showNameWrapper.eq(ModelLibrary::getCreatedBy, LoginUtil.currentUserId());
            nameEnWrapper.eq(ModelLibrary::getCreatedBy, LoginUtil.currentUserId());
        }
        if (showNameWrapper.count() > 0) {
            throw new ServiceException("模型库名称重复，不允许复制");
        }
        if (nameEnWrapper.count() > 0) {
            throw new ServiceException("模型库英文名称重复，不允许复制");
        }

        String uniqueId = UUID.fastUUID().toString(true);
        // 创建远程仓库 uniqueId
        vcsService.createRemoteRepository(uniqueId);

        ModelLibrary library = BeanUtil.copyProperties(addForm, ModelLibrary.class);
        library.setIsCommon(isCommon);
        library.setUniqueId(uniqueId);

        // 新建一个空目录作为项目库本地目录
        String nameEn = addForm.getNameEn();
        String outputDir = LocalCacheUtil.obtainModelLibraryCacheRandomPath();
        String libraryRootPath = Paths.get(outputDir, nameEn).toAbsolutePath().toString();
        String hashCommit = vcsService.init(library.getUniqueId(), libraryRootPath);
        // 将originLocalPath指定的版本的数据拷贝至libraryRootPath目录
        vcsService.copy(originLocalPath, originCommitHash, libraryRootPath);
        String commitMsg = "复制模型库";
        String commitHash = vcsService.commit(libraryRootPath, commitMsg);

        ModelLibraryCommit modelLibraryCommit = new ModelLibraryCommit();
        modelLibraryCommit.setName(commitMsg);
        modelLibraryCommit.setDescribed(commitMsg);
        modelLibraryCommit.setLibraryUniqueId(uniqueId);
        modelLibraryCommit.setCommitHash(commitHash);
        modelLibraryCommitMapper.insert(modelLibraryCommit);

        Long startCommitId = modelLibraryCommit.getId();

        // 建立模型库
        library.setStartCommitId(startCommitId);
        library.setLocalPath(libraryRootPath);
        save(library);

        // 在数据赋值好后再创建
        String initVersion = "v1.0.0";
        ModelLibraryVersion modelLibraryVersion = new ModelLibraryVersion();
        modelLibraryVersion.setName(initVersion);
        modelLibraryVersion.setDescribed(initVersion);
        modelLibraryVersion.setLibraryUniqueId(uniqueId);
        modelLibraryVersion.setCommitId(startCommitId);
        modelLibraryVersion.setCommitHash(commitHash);
        modelLibraryVersionMapper.insert(modelLibraryVersion);

        // 进行业务数据的拷贝
        copyBusinessData(originLibraryUniqueId, originTargetCommitId, library.getId(), library.getUniqueId(), startCommitId);
        // 刷新libraryId和modelId
        refreshBusinessId(library.getId(), library.getUniqueId());
    }

    private void copyBusinessData(String libraryUniqueId, Long commitId, Long targetLibraryId, String targetUniqueId, Long startCommitId) {
        Map<String, String> uniqueIdMap = new HashMap<>();
        List<ParaModule> moduleList = this.baseMapper.findModel(libraryUniqueId, commitId);
        moduleList.forEach(a -> {
            a.setId(null);
            a.setLibraryId(targetLibraryId);
            a.setLibraryUniqueId(targetUniqueId);
            String uniqueId = UUID.randomUUID().toString(true);
            uniqueIdMap.put(a.getUniqueId(), uniqueId);
            a.setUniqueId(uniqueId);
            a.setIsDeleted(ParaModuleIsDeletedEnum.NO.getCode());
            a.setStartCommitId(startCommitId);
        });
        paraModuleService.saveBatch(moduleList);
        moduleList = null; // help gc

        // 更新模型JSON数据
        List<ParaModuleJson> jsonList = this.baseMapper.findModelJson(libraryUniqueId, commitId);
        jsonList.forEach(json -> {
            json.setId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            String modelUniqueId = json.getModelUniqueId();
            json.setModelUniqueId(uniqueIdMap.get(modelUniqueId));
            json.setLibraryUniqueId(targetUniqueId);
            json.setStartCommitId(startCommitId);
        });
        paraModuleJsonService.saveBatch(jsonList);
        jsonList = null; // help gc

        List<BehaviorProcessorMap> behaviorProcessorMapList = this.baseMapper.findBehaviorProcessorMap(libraryUniqueId, commitId);
        behaviorProcessorMapList.forEach(json -> {
            json.setId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            String modelUniqueId = json.getModelUniqueId();
            json.setModelUniqueId(uniqueIdMap.get(modelUniqueId));
            json.setLibraryUniqueId(targetUniqueId);
            json.setLibraryId(targetLibraryId);
            json.setStartCommitId(startCommitId);
        });
        behaviorProcessorMapService.saveBatch(behaviorProcessorMapList);
        behaviorProcessorMapList = null;

        List<BehaviorNode> behaviorNodeList = this.baseMapper.findBehaviorNode(libraryUniqueId, commitId);
        behaviorNodeList.forEach(json -> {
            json.setId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            json.setLibraryId(targetLibraryId);
            json.setLibraryUniqueId(targetUniqueId);
            json.setStartCommitId(startCommitId);
        });
        behaviorNodeService.saveBatch(behaviorNodeList);
        behaviorNodeList = null;

        List<ModelCategoryForm> modelCategoryFormList = this.baseMapper.findModelCategoryForm(libraryUniqueId, commitId);
        modelCategoryFormList.forEach(json -> {
//            json.setCategoryId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            json.setLibraryId(targetLibraryId);
            json.setLibraryUniqueId(targetUniqueId);
            json.setStartCommitId(startCommitId);
        });
        modelCategoryFormService.saveModelCategoryList(modelCategoryFormList);
//        modelCategoryFormService.saveBatch(modelCategoryFormList);
        modelCategoryFormList = null;

        List<ModelLiteratureMap> modelLiteratureMapList = this.baseMapper.findModelLiteratureMap(libraryUniqueId, commitId);
        modelLiteratureMapList.forEach(json -> {
            json.setId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            String modelUniqueId = json.getModelUniqueId();
            json.setModelUniqueId(uniqueIdMap.get(modelUniqueId));
            json.setLibraryUniqueId(targetUniqueId);
            json.setStartCommitId(startCommitId);
        });
        modelLiteratureMapService.saveBatch(modelLiteratureMapList);
        modelLiteratureMapList = null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void del(Long id, Long userId) {
        ModelLibrary oldLibrary = checkLibrary(id);
        clear(oldLibrary.getUniqueId());

        // 清除引擎对该模型库的插件占用
        ModelJniInvokeManager.clearLibraryIntegrationDir(id);
        // 删除模型库本地缓存
        try {
            String localPath = oldLibrary.getLocalPath();
            if (StringUtils.isNotBlank(localPath)) {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(oldLibrary.getLocalPath()));
            }
        } catch (Exception e) {
            LOGGER.warn(String.format("删除模型库的本地缓存异常, 模型库ID:%s", id), e);
        }
    }

    @Override
    public ModelLibraryCommit lastCommit(String libraryUniqueId) {
        Page<ModelLibraryCommit> modelLibraryCommitPage = modelLibraryCommitMapper.selectPage(new Page<>(0, 1),
                new LambdaQueryWrapper<ModelLibraryCommit>()
                        .eq(ModelLibraryCommit::getLibraryUniqueId, libraryUniqueId)
                        .orderByDesc(ModelLibraryCommit::getId));
        List<ModelLibraryCommit> records = modelLibraryCommitPage.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return null;
        }
        return records.get(0);
    }

    @Override
    public Long lastCommitId(String libraryUniqueId) {
        Page<ModelLibraryCommit> modelLibraryCommitPage = modelLibraryCommitMapper.selectPage(new Page<>(0, 1),
                new LambdaQueryWrapper<ModelLibraryCommit>()
                        .eq(ModelLibraryCommit::getLibraryUniqueId, libraryUniqueId)
                        .orderByDesc(ModelLibraryCommit::getId));
        List<ModelLibraryCommit> records = modelLibraryCommitPage.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return -1L;
        }
        return records.get(0).getId();
    }

    private ModelLibraryCommit lastCommitWithCommitHash(String libraryUniqueId) {
        Page<ModelLibraryCommit> modelLibraryCommitPage = modelLibraryCommitMapper.selectPage(new Page<>(0, 1),
                new LambdaQueryWrapper<ModelLibraryCommit>()
                        .eq(ModelLibraryCommit::getLibraryUniqueId, libraryUniqueId)
                        .isNotNull(ModelLibraryCommit::getCommitHash)
                        .orderByDesc(ModelLibraryCommit::getId));
        List<ModelLibraryCommit> records = modelLibraryCommitPage.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return null;
        }
        return records.get(0);
    }

    private ModelLibraryVersion lastVersion(String libraryUniqueId) {
        Page<ModelLibraryVersion> versions = modelLibraryVersionMapper.selectPage(new Page<>(0, 1),
                new LambdaQueryWrapper<ModelLibraryVersion>()
                        .eq(ModelLibraryVersion::getLibraryUniqueId, libraryUniqueId)
                        .orderByDesc(ModelLibraryVersion::getId));
        List<ModelLibraryVersion> records = versions.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return null;
        }
        return records.get(0);
    }

    /**
     * 当该模型库下不存在任何模型后, 物理删除模型库（磁盘文件+minio文件）
     *
     * @param libraryUniqueId
     */
    private void clear(String libraryUniqueId) {
        remove(new LambdaQueryWrapper<ModelLibrary>().eq(ModelLibrary::getUniqueId, libraryUniqueId));
        paraModuleService.remove(new LambdaQueryWrapper<ParaModule>().eq(ParaModule::getLibraryUniqueId, libraryUniqueId));
        paraModuleJsonService.remove(new LambdaQueryWrapper<ParaModuleJson>().eq(ParaModuleJson::getLibraryUniqueId, libraryUniqueId));
        behaviorProcessorMapService.remove(new LambdaQueryWrapper<BehaviorProcessorMap>().eq(BehaviorProcessorMap::getLibraryUniqueId, libraryUniqueId));
        behaviorNodeService.remove(new LambdaQueryWrapper<BehaviorNode>().eq(BehaviorNode::getLibraryUniqueId, libraryUniqueId));
        // 分类
        modelCategoryFormService.remove(new LambdaQueryWrapper<ModelCategoryForm>().eq(ModelCategoryForm::getLibraryUniqueId, libraryUniqueId));

        modelLibraryVersionMapper.delete(new LambdaQueryWrapper<ModelLibraryVersion>().eq(ModelLibraryVersion::getLibraryUniqueId, libraryUniqueId));
        modelLibraryCommitMapper.delete(new LambdaQueryWrapper<ModelLibraryCommit>().eq(ModelLibraryCommit::getLibraryUniqueId, libraryUniqueId));

        // 删除远程目录
        vcsService.removeRemoteRepository(libraryUniqueId);
    }


    /**
     * 当该模型库下的任意一个模型存在时, 恢复模型库的数据
     *
     * @param id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recover(Long id) {
        ModelLibrary oldLibrary = getById(id);
        if (Objects.isNull(oldLibrary)) {
            throw new ServiceException("未找到模型库");
        }
        // 检查是否需要恢复
        if (CommonConstants.FALSE.equals(oldLibrary.getIsDelete())) {
            // 不需要恢复
            return;
        }
        int modelAliveCount = paraModuleService.count(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getLibraryId, id)
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.YES.getCode()));
        if (modelAliveCount == 0) {
            // 模型库下不存在存活的模型，不恢复该模型库
            return;
        }

        String name = oldLibrary.getName();
        // 检查重名
        Integer libraryCount = lambdaQuery()
                .eq(ModelLibrary::getName, name)
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .count();
        if (libraryCount > 0) {
            throw new ServiceException("已存在同名模型库，不能恢复该模型库");
        }

        ModelLibrary logicDelete = new ModelLibrary();
        logicDelete.setId(id);
        logicDelete.setIsDelete(CommonConstants.FALSE);
        updateById(logicDelete);
    }

    @Override
    public ModelLibraryVo info(Long libraryId) {
        ModelLibrary modelLibrary = getById(libraryId);
        if (modelLibrary == null) {
            return null;
        }
        return BeanUtil.copyProperties(modelLibrary, ModelLibraryVo.class);
    }

    @Override
    public void downloadLibrary(Long id, boolean encrypt, HttpServletResponse response) {

        // localPath：模型库本地位置
        String localPath = getModuleLibraryLocalPath(id);
        ModelLibrary modelLibrary = getById(id);

        String modelLibraryDownloadTmp = LocalCacheUtil.genModelCommonCacheRandomPath("ModelLibraryDownloadTmp");

        String name = FileUtil.getName(localPath);
        String tmpDirPath = Paths.get(modelLibraryDownloadTmp, name).toAbsolutePath().toString();
        FileUtil.copyContent(FileUtil.file(localPath), FileUtil.file(tmpDirPath), true);
        dealPlatformCategoryInfoAndDescriptionInModelLibraryDirWhenExport(tmpDirPath, id, null);

        // filePath：zip文件位置
        String filePath = Paths.get(modelLibraryDownloadTmp, "download.zip").toAbsolutePath().toString();
        ParallelUtil.zip(FileUtil.file(filePath), StandardCharsets.UTF_8, true, pathName -> {
            // 去掉.git目录
            File file = Paths.get(tmpDirPath, ".git").toFile();
            return !FileUtil.isSub(file, pathName);
        }, FileUtil.file(tmpDirPath));
        try {
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(modelLibrary.getName() + ".zip", "UTF-8"));
            if (encrypt) {
                byte[] zipData = FileUtils.readFileToByteArray(new File(filePath));
                libraryEncryptor.encryptLibrary(zipData, response.getOutputStream());
            } else {
                InputStream inputStream = Files.newInputStream(new File(filePath).toPath());
                IOUtils.copy(inputStream, response.getOutputStream());
            }
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("下载模型库失败", e);
            throw new ServiceException("下载模型库失败");
        } finally {
            try {
                FileUtil.del(modelLibraryDownloadTmp);
            } catch (Exception ignore) {

            }
        }
    }

    /**
     * 同步本地记录至远程服务，只进行版本下的小提交，不执行版本发布
     *
     * @param libraryId
     */
    @Override
    public synchronized void syncLocalToVcsServer(Long libraryId) {
        syncLocalToVcsServer(libraryId, "系统提交");
    }

    @Override
    public void syncLocalToVcsServer(Long libraryId, String commitMsg) {
        ModelLibrary library = getById(libraryId);
        String libraryUniqueId = library.getUniqueId();
        log.debug("同步模型库本地数据至中心服务器, libraryId:{}", libraryId);
        String localPath = getModuleLibraryLocalPath(libraryId);

        // 进行提交
        String commitHash = vcsService.commit(localPath, commitMsg);

        ModelLibraryCommit commit = new ModelLibraryCommit();
        commit.setLibraryUniqueId(libraryUniqueId);
        commit.setName(commitMsg);
        commit.setCommitHash(commitHash);
        modelLibraryCommitMapper.insert(commit);
    }

    @Override
    public void syncLocalToVcsServer(Long libraryId, Long commitId, String commitMsg) {
        log.debug("同步模型库本地数据至中心服务器, libraryId:{}", libraryId);
        String localPath = getModuleLibraryLocalPath(libraryId);

        // 进行提交
        String commitHash = vcsService.commit(localPath, commitMsg);
        ModelLibraryCommit update = new ModelLibraryCommit();
        update.setId(commitId);
        update.setCommitHash(commitHash);
        modelLibraryCommitMapper.updateById(update);

    }

    /**
     * 添加一个commit，未填充commitHash
     *
     * @param libraryUniqueId
     * @param msg
     * @return
     */
    @Override
    public ModelLibraryCommit addCommit(String libraryUniqueId, String msg) {
        ModelLibraryCommit commit = new ModelLibraryCommit();
        commit.setLibraryUniqueId(libraryUniqueId);
        commit.setName(msg);
        commit.setDescribed(msg);
        modelLibraryCommitMapper.insert(commit);
        return commit;
    }

    /**
     * 获取模型库的本地路径
     * 1、如果模型库未记录localPath，则进行拉取模型库，新建本地目录
     * 2、如果模型库记录了localPath，本地目录不存在， 则将模型库直接拉到指定的localPath中
     *
     * @param libraryId
     * @return
     */
    @Override
    public synchronized String getModuleLibraryLocalPath(Long libraryId) {
        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library)) {
            throw new ServiceException("模型库不存在");
        }
        String localPath = library.getLocalPath();
        String libraryUniqueId = library.getUniqueId();
        if (!FileUtil.exist(localPath)) {
            vcsService.initPull(libraryUniqueId, localPath);
        }
        // 拉取更新
        vcsService.update(localPath);
        return localPath;
    }

    /**
     * 从模型集成服务中拉取分类等
     *
     * @param libraryId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pullIntegrationModelCategory(Long libraryId) {

        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library)) {
            throw new ServiceException("模型库不存在");
        }
        String libraryUniqueId = library.getUniqueId();
        String commitMsg = "拉取集成模型";
        Long commitId = addCommit(libraryUniqueId, commitMsg).getId();

        // 判断是否已经拉取过集成模型
        List<ModelCategoryForm> list = modelCategoryFormService.list(new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getIsIntegration, CommonConstants.TRUE));
        if (CollectionUtil.isNotEmpty(list)) {
            throw new ServiceException("当前模型库已拉取过集成模型，请清除后再拉取");
        }

        String moduleLibraryLocalPath = getModuleLibraryLocalPath(libraryId);
        Path dllPath = Paths.get(moduleLibraryLocalPath, GlobalConst.INTEGRATION_DLL_PATH);
        Path integrationPath = Paths.get(moduleLibraryLocalPath, GlobalConst.INTEGRATION_DIR_PATH);
        // 清除原有集成模型
        modelCategoryFormService.remove(new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getIsIntegration, CommonConstants.TRUE));
        // 清除集成目录
        FileUtil.del(integrationPath);

        List<IntegrateModelCategoryFeign> categories = ResultHandleUtil.handle(() -> {
            log.info("拉取集成模型, 从模型开发服务获取集成模型分类");
            return integrateFeignClient.integrateCategory();
        }, "获取集成模型分类异常");
        // 将categories入库
        if (CollectionUtil.isEmpty(categories)) {
            return;
        }

        // 组件模型的顶级目录path
        String componentModelTopEnginePath = String.join(".", ModelCategoryEnum.ENTITY.getMsg(), ModelCategoryEnum.SUMODULES.getMsg());
        ModelCategoryForm componentModelTop = modelCategoryFormService.getClassificationByEngineClassification(componentModelTopEnginePath, libraryId);
        String componentModelTopShowPath = componentModelTop.getShowPath();
        Long componentModelTopCategoryId = componentModelTop.getCategoryId();

        Map<String, IntegrationModelCategoryDto> topMap = new HashMap<>();
        // 获取到模型文件
        String pullIntegrationCacheDir = LocalCacheUtil.genModelCommonCacheRandomPath("PullIntegration");
        try {
            List<IntegrationModelExportReq> reqs = new ArrayList<>();
            for (IntegrateModelCategoryFeign integrateModelCategoryFeign : categories) {
                if (!integrateModelCategoryFeign.isOk()) {
                    continue;
                }
                String name = integrateModelCategoryFeign.getName();
                String version = integrateModelCategoryFeign.getVersion();
                // 正常进行处理
                IntegrationModelExportReq req = new IntegrationModelExportReq();
                req.setModelName(name);
                req.setModelVersion(version);
                reqs.add(req);
            }

            log.info("拉取集成模型, 从模型开发服务获取集成模型, 请求参数:{}", JsonObjectUtil.toJsonString(reqs));
            Response response = integrateFeignClient.downloadFile(reqs);
            InputStream inputStream = response.body().asInputStream();

            File dllDir = dllPath.toFile();
            String dllPathStr = dllPath.toAbsolutePath().toString();
            log.info("拉取集成模型, 下载集成模型文件至{}", dllDir.getAbsoluteFile());
            cn.hutool.core.util.ZipUtil.unzip(inputStream, dllDir, StandardCharsets.UTF_8);

            List<IntegrationModelCategoryDto> secs = new ArrayList<>();
            for (IntegrateModelCategoryFeign integrateModelCategoryFeign : categories) {
                if (!integrateModelCategoryFeign.isOk()) {
                    continue;
                }
                String category = integrateModelCategoryFeign.getCategory();
                String name = integrateModelCategoryFeign.getName();
                String version = integrateModelCategoryFeign.getVersion();

                File grammarFile = Paths.get(dllPathStr, name, "grammar").toFile();
                String[] agFiles = grammarFile.list((dir, name1) -> name1.endsWith(".ag"));
                if (Objects.isNull(agFiles) || agFiles.length == 0) {
                    log.error("获取集成模型, 未找到ag文件, name:{}, version:{}", name, version);
                    // 丢失AG文件的，直接忽略
                    continue;
                }
                String agFileName = agFiles[0];
                String agFilePath = GlobalConst.INTEGRATION_DLL_PATH + "/" + name + "/" + "grammar/" + agFileName;

                String parameterFilePath = GlobalConst.INTEGRATION_DLL_PATH + "/" + name + "/" + name + ".json";
                String realParameterFilePath = Paths.get(moduleLibraryLocalPath, parameterFilePath).toAbsolutePath().toString();
                if (!FileUtil.exist(realParameterFilePath)) {
                    throw new ServiceException("未找到参数文件");
                }

                // 找寻dll
                List<String> dllFiles = new ArrayList<>();
                File pluginDllDir = Paths.get(dllPathStr, name, "dll").toFile();
                FileUtil.walkFiles(pluginDllDir, file -> {
                    String name1 = file.getName();
                    if (name1.endsWith(".dll")) {
                        dllFiles.add(Paths.get(file.getAbsolutePath()).toString().substring(pluginDllDir.getAbsolutePath().length() + 1));
                    }
                });
                if (CollectionUtil.isEmpty(dllFiles)) {
                    throw new ServiceException("未找到dll文件");
                }

                // category: xxx.xxx.xxx
                String[] categorySplit = category.split("\\.");
                IntegrationModelCategoryDto target = null;
                long currentCategory = 2L;
                boolean isFirst = true;
                Map<String, IntegrationModelCategoryDto> currentMap = topMap;
                StringBuilder enginePathBuilder = new StringBuilder();
                enginePathBuilder.append(componentModelTopEnginePath);
                for (String categoryInner : categorySplit) {
                    // 拼接enginePath
                    enginePathBuilder.append(".").append(categoryInner);
                    target = currentMap.get(categoryInner);
                    if (Objects.isNull(target)) {
                        target = new IntegrationModelCategoryDto();
                        target.setName(categoryInner);
                        target.setLibraryId(libraryId);
                        target.setLibraryUniqueId(libraryUniqueId);
                        target.setStartCommitId(commitId);
                        if (isFirst) {
                            target.setParentId(componentModelTopCategoryId);
                            target.setParentShowPath(componentModelTopShowPath);
                        }
                        target.setCurrentCategory(currentCategory);
                        target.setVersion(version);
                        target.setCreatedBy(LoginUtil.currentUserId());
                        target.setUpdatedBy(LoginUtil.currentUserId());
                        target.setEnginePath(enginePathBuilder.toString());
                        currentMap.put(categoryInner, target);
                    }
                    isFirst = false;
                    currentCategory += 1;
                    currentMap = target.getChildrenMap();
                }
                if (Objects.isNull(target)) {
                    throw new ServiceException("集成模型的模型分类处理异常");
                }

                // 当前挂载的集成模型
                Map<String, IntegrationModelCategoryDto> childrenMap = target.getChildrenMap();
                IntegrationModelCategoryDto sec = childrenMap.get(name);
                if (Objects.isNull(sec)) {
                    sec = new IntegrationModelCategoryDto();
                    sec.setName(name);
                    sec.setCategory(category);
                    sec.setLibraryId(libraryId);
                    sec.setLibraryUniqueId(libraryUniqueId);
                    sec.setStartCommitId(commitId);
                    sec.setCurrentCategory(currentCategory);
                    sec.setVersion(version);
                    sec.setCreatedBy(LoginUtil.currentUserId());
                    sec.setUpdatedBy(LoginUtil.currentUserId());
                    sec.setEnginePath(String.join(".", componentModelTopEnginePath, category, name));

                    sec.setAgFilePath(agFilePath);
                    sec.setParameterFilePath(parameterFilePath);
                    sec.setDllFilePaths(String.join(" ", dllFiles));
                    childrenMap.put(name, sec);
                    secs.add(sec);
                }
            }

            // 填充集成模型的参数信息
            String output = Paths.get(pullIntegrationCacheDir, "output.json").toAbsolutePath().toString();
            List<String> plugins = secs.stream().map(IntegrationModelCategoryDto::getEnginePath).distinct().collect(Collectors.toList());
            // 强制重新加载插件
            ModelJniInvokeManager.setCurrentNeedLoadPlugin(new ModelJniInvokeManager.LibraryPluginLoad(libraryId, plugins));
            ModelImportUtil.getIntegrateTypesObjToFile(libraryId, output);

            String data = FileUtil.readUtf8String(output);
            JSONArray nativeTypes = JSON.parseObject(data).getJSONArray("nativeTypes");
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            List<ComponentInfo> baseClassInfoList = objectMapper.readValue(nativeTypes.toJSONString(), new TypeReference<List<ComponentInfo>>() {
            });
            Map<String, ComponentInfo> baseComponentInfoMap = baseClassInfoList.stream()
                    .collect(Collectors.toMap(info -> info.getParaModule().getModule(),
                            info -> info, (i1, i2) -> i2));

            for (IntegrationModelCategoryDto integrationModelCategoryDto : secs) {
                String engineName = integrationModelCategoryDto.getName();
                integrationModelCategoryDto.setType(engineName);
                ComponentInfo componentInfo = baseComponentInfoMap.get(engineName);
                if (Objects.isNull(componentInfo)) {
                    log.error("未获取集成模型的参数信息, 名称:{}", engineName);
                    throw new ServiceException("未获取集成模型的参数信息");
                }

                // 处理类型
                String componentType = componentInfo.getParaModule().getType();
                if (StringUtils.isBlank(componentType)) {
                    // 给一个默认的类型
                    componentInfo.getParaModule().setType(ComponentTypeUtil.guessIntegrationComponentType(integrationModelCategoryDto.getEnginePath()));
                }
                // 设置分类
                componentInfo.getParaModule().setClassification(integrationModelCategoryDto.getEnginePath());

                integrationModelCategoryDto.setJson(JsonObjectUtil.toJsonString(componentInfo));
            }
        } catch (Exception e) {
            log.error("获取集成模型文件异常", e);
            // 将模型库内的集成模型目录删除
            try {
                FileUtil.del(integrationPath);
            } catch (Exception ignore) {

            }
            if (e instanceof ServiceException) {
                throw (ServiceException) e;
            } else {
                throw new ServiceException("获取集成模型文件异常");
            }
        } finally {
            try {
                FileUtil.del(pullIntegrationCacheDir);
            } catch (Exception ignore) {
            }
        }

        // 批量保存集成模型
        batchSaveIntegrationModelCategory(topMap.values());
        // 同步模型库变动
        syncLocalToVcsServer(libraryId, commitId, commitMsg);
    }

    @Override
    public void clearIntegrationModel(Long libraryId) {

        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library)) {
            throw new ServiceException("模型库不存在");
        }
        String libraryUniqueId = library.getUniqueId();
        Long lastCommitId = lastCommitId(libraryUniqueId);

        String commitMsg = "清除集成模型";
        ModelLibraryCommit commit = addCommit(libraryUniqueId, commitMsg);
        Long commitId = commit.getId();

        // 删除集成模型
        List<ParaModule> paraModules = paraModuleService.list(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getLibraryId, libraryId)
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .eq(ParaModule::getIsIntegration, CommonConstants.TRUE));
        if (CollectionUtil.isNotEmpty(paraModules)) {
            paraModuleService.deleteModels(lastCommitId, commitId, libraryId, paraModules);
        }

        // 删除集成模型的分类
        List<ModelCategoryForm> categories = modelCategoryFormService.list(new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getIsIntegration, CommonConstants.TRUE));
        if (CollectionUtil.isNotEmpty(categories)) {
            paraModuleService.deleteIntegrationNativeInModelLibraryLocalDir(lastCommitId, commitId, libraryId, categories);
        }

        clearIntegrationModelDir(libraryId);
        syncLocalToVcsServer(libraryId, commit.getId(), commitMsg);
    }

    /**
     * 移除模型库中的集成模型数据
     *
     * @param libraryId 模型库ID
     */
    @Override
    public void clearIntegrationModelDir(Long libraryId) {
        ModelLibrary byId = getById(libraryId);
        if (Objects.isNull(byId)) {
            throw new ServiceException("模型库不存在");
        }
        // 强制清除集成模型数据
        ModelJniInvokeManager.clearLibraryIntegrationDir(libraryId);
        String moduleLibraryLocalPath = getModuleLibraryLocalPath(libraryId);
        // 清除目录
        FileUtil.del(Paths.get(moduleLibraryLocalPath, GlobalConst.INTEGRATION_DIR_PATH));
    }

    /**
     * 批量保存集成模型分类
     *
     * @param tree 集成模型分类的树形结构
     */
    private void batchSaveIntegrationModelCategory(Collection<IntegrationModelCategoryDto> tree) {
        if (CollectionUtil.isEmpty(tree)) {
            return;
        }
        for (IntegrationModelCategoryDto integrationModelCategory : tree) {
            // 查询当前模型库中是否存在该分类
            ModelCategoryForm target = null;
            List<ModelCategoryForm> list = modelCategoryFormService.list(new LambdaQueryWrapper<ModelCategoryForm>()
                    .eq(ModelCategoryForm::getLibraryId, integrationModelCategory.getLibraryId())
                    .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                    .eq(ModelCategoryForm::getParentId, integrationModelCategory.getParentId())
                    .eq(ModelCategoryForm::getEnginePath, integrationModelCategory.getEnginePath()));
            if (CollectionUtil.isNotEmpty(list)) {
                target = list.get(0);
            }
            // 当前模型库中不存在该分类则新建该分类
            if (Objects.isNull(target)) {
                ModelCategoryForm modelCategoryForm = new ModelCategoryForm();
                modelCategoryForm.setCurrentCategory(integrationModelCategory.getCurrentCategory());
                modelCategoryForm.setCategoryName(integrationModelCategory.getName());
                modelCategoryForm.setParentId(integrationModelCategory.getParentId());
                modelCategoryForm.setDescrip("");
                modelCategoryForm.setEnginePath(integrationModelCategory.getEnginePath());
                modelCategoryForm.setShowPath(integrationModelCategory.getParentShowPath() + "." + modelCategoryForm.getCategoryName());
                // 标记为集成模型的分类
                modelCategoryForm.setIsIntegration(CommonConstants.TRUE);

                modelCategoryForm.setCreatedBy(integrationModelCategory.getCreatedBy() + "");
                modelCategoryForm.setUpdatedBy(integrationModelCategory.getUpdatedBy() + "");

                // 集成模型相关的字段
                modelCategoryForm.setParameterFilePath(integrationModelCategory.getParameterFilePath());
                modelCategoryForm.setAgFilePath(integrationModelCategory.getAgFilePath());
                modelCategoryForm.setDllFilePaths(integrationModelCategory.getDllFilePaths());
                modelCategoryForm.setType(integrationModelCategory.getType());
                modelCategoryForm.setJson(integrationModelCategory.getJson());

                modelCategoryForm.setLibraryId(integrationModelCategory.getLibraryId());
                modelCategoryForm.setLibraryUniqueId(integrationModelCategory.getLibraryUniqueId());

                // 模型库版本管理相关的字段
                modelCategoryForm.setStartCommitId(integrationModelCategory.getStartCommitId());

                modelCategoryFormService.save(modelCategoryForm);
                target = modelCategoryForm;
            }

            ModelCategoryForm t = target;
            Collection<IntegrationModelCategoryDto> values = integrationModelCategory.getChildrenMap().values();
            values.forEach(k -> {
                k.setParentId(t.getCategoryId());
                k.setParentShowPath(t.getShowPath());
            });
            batchSaveIntegrationModelCategory(values);
        }
    }

    public boolean startSyncingThrowing(Long libraryId) {
        ModelLibrary library = getById(libraryId);
        if (SyncRemoteRepositoryStatusEnum.SYNCING.name().equals(library.getStatus())) {
            String syncTime = library.getSyncTime();
            DateTime parse = DateUtil.parse(syncTime, "yyyy-MM-dd HH:mm:ss");
            if (parse.between(new Date(), DateUnit.SECOND) > 50 * 60) {
                throw new ServiceException("当前模型库正在同步远程模型库，请稍后再试");
            }
        }
        ModelLibrary update = new ModelLibrary();
        update.setId(libraryId);
        update.setStatus(SyncRemoteRepositoryStatusEnum.SYNCING.name());
        updateById(update);

        return true;
    }

    @Override
    public boolean startSyncing(Long libraryId) {
        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library) || CommonConstants.TRUE.equals(library.getIsDelete())) {
            return false;
        }
        if (SyncRemoteRepositoryStatusEnum.SYNCING.name().equals(library.getStatus())) {
            String syncTime = library.getSyncTime();
            DateTime parse = DateUtil.parse(syncTime, "yyyy-MM-dd HH:mm:ss");
            if (parse.between(new Date(), DateUnit.SECOND) > 50 * 60) {
                return false;
            }
        }

        ModelLibrary update = new ModelLibrary();
        update.setId(libraryId);
        update.setStatus(SyncRemoteRepositoryStatusEnum.SYNCING.name());
        update.setSyncTime(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        updateById(update);
        return true;
    }

    @Override
    public boolean endSyncing(Long libraryId) {
        ModelLibrary update = new ModelLibrary();
        update.setId(libraryId);
        update.setStatus(SyncRemoteRepositoryStatusEnum.INIT.name());
        update.setSyncTime(DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        updateById(update);
        return true;
    }

    /**
     * 同步远程模型库
     *
     * @param libraryId
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void syncRemoteLibrary(Long libraryId) throws ExecutionException, InterruptedException {
        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library) || CommonConstants.TRUE.equals(library.getIsDelete())) {
            throw new ServiceException("模型库不存在");
        }
        String libraryUniqueId = library.getUniqueId();
        // 执行克隆并拷贝至localPath
        String subDir = library.getSubDir();
        VcsService.RepositoryInfo info = vcsService.cloneShallowRemoteRepositoryToLocal(library.getRemoteUri(), library.getAccessToken(), library.getBranch(), subDir);

        try {
            if (info.getCommitHash().equals(library.getLastSyncCommit())) {
                // 相同不进行操作
                log.debug("当前模型库无任何更新, 不执行同步");
                return;
            }
            String dirPath = info.getDir();

            Long lastCommitId = lastCommitId(libraryUniqueId);
            // 清除模型库所有的数据
            ParaModule updateParaModule = new ParaModule();
            updateParaModule.setIsDeleted(CommonConstants.TRUE);
            updateParaModule.setEndCommitId(lastCommitId);
            paraModuleService.update(updateParaModule, new LambdaQueryWrapper<ParaModule>().eq(ParaModule::getLibraryUniqueId, libraryUniqueId));

            ParaModuleJson updateParaModuleJson = new ParaModuleJson();
            updateParaModuleJson.setIsDeleted(CommonConstants.TRUE);
            updateParaModuleJson.setEndCommitId(lastCommitId);
            paraModuleJsonService.update(updateParaModuleJson, new LambdaQueryWrapper<ParaModuleJson>().eq(ParaModuleJson::getLibraryUniqueId, libraryUniqueId));

            BehaviorProcessorMap updateBehaviorMap = new BehaviorProcessorMap();
            updateBehaviorMap.setIsDeleted(CommonConstants.TRUE);
            updateBehaviorMap.setEndCommitId(lastCommitId);
            behaviorProcessorMapService.update(updateBehaviorMap, new LambdaQueryWrapper<BehaviorProcessorMap>().eq(BehaviorProcessorMap::getLibraryUniqueId, libraryUniqueId));

            BehaviorNode updateBehaviorNode = new BehaviorNode();
            updateBehaviorNode.setIsDeleted(CommonConstants.TRUE);
            updateBehaviorNode.setEndCommitId(lastCommitId);
            behaviorNodeService.update(updateBehaviorNode, new LambdaQueryWrapper<BehaviorNode>().eq(BehaviorNode::getLibraryUniqueId, libraryUniqueId));

            // 分类这里不移除, 在initModelLIbrary里移除
//        modelCategoryFormService.remove(new LambdaQueryWrapper<ModelCategoryForm>().eq(ModelCategoryForm::getLibraryUniqueId, libraryUniqueId));

            // 删除模型库本地缓存
            String localPath = library.getLocalPath();
            try {
                if (StringUtils.isNotBlank(localPath)) {
                    File[] files = new File(localPath).listFiles();
                    if (files != null) {
                        for (File file : files) {
                            if (!file.isDirectory() || !".git".equals(file.getName())) {
                                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(file.toPath());
                            }
                        }
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("删除模型库的本地缓存异常, 模型库ID:{}", libraryId, e);
            }

            if (StringUtils.isNotBlank(subDir)) {
                dirPath = Paths.get(dirPath, subDir).toString();
            }
            FileUtil.copyContent(FileUtil.file(dirPath), FileUtil.file(localPath), true);

            // 进行初始化
            initModelLibrary(libraryId, libraryUniqueId, dirPath, localPath);
            ModelLibrary libraryUpdate = new ModelLibrary();
            libraryUpdate.setId(libraryId);
            libraryUpdate.setLastSyncCommit(info.getCommitHash());
            updateById(libraryUpdate);
        } finally {
            try {
                com.vire.code.scenario.scenario.utils.FileUtil.deleteDirectoryForce(Paths.get(info.getDir()));
            } catch (Exception ignore) {

            }
        }
    }

    @Override
    public List<ModelLibraryVo> listAll() {
        // 按模型库名称排序
        LambdaQueryWrapper<ModelLibrary> queryWrapper = new LambdaQueryWrapper<ModelLibrary>()
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .and(a -> a.eq(ModelLibrary::getIsCommon, 1).or().eq(ModelLibrary::getCreatedBy, LoginUtil.currentUserId()))
                .orderByAsc(ModelLibrary::getName);
        List<ModelLibrary> list = list(queryWrapper);
        list.forEach(a -> {
            String status = a.getStatus();
            if (SyncRemoteRepositoryStatusEnum.SYNCING.name().equals(status)) {
                if (DateUtil.parse(a.getSyncTime(), "yyyy-MM-dd HH:mm:ss").between(new Date(), DateUnit.SECOND) > 50 * 60) {
                    a.setStatus(SyncRemoteRepositoryStatusEnum.INIT.name());
                }
            }
        });
        List<ModelLibraryVo> libraryVos = BeanUtil.copyToList(list, ModelLibraryVo.class);
        return libraryVos;
    }

    @Override
    public List<ModelLibraryVo> listWithVersion() {
        List<ModelLibraryVo> libraryVos = listAll();

        List<String> uniqueIdList = libraryVos.stream().map(ModelLibraryVo::getUniqueId).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(uniqueIdList)) {
            List<ModelLibraryVersion> versionList = this.baseMapper.findVersionWithModel(uniqueIdList);
            Map<String, List<ModelLibraryVersionVo>> uniqueIdVersionMap = BeanUtil.copyToList(versionList, ModelLibraryVersionVo.class).stream()
                    .collect(Collectors.groupingBy(ModelLibraryVersionVo::getLibraryUniqueId));
            for (ModelLibraryVo libraryVo : libraryVos) {
                String uniqueId = libraryVo.getUniqueId();
                List<ModelLibraryVersionVo> versionVos = uniqueIdVersionMap.getOrDefault(uniqueId, new ArrayList<>());
                libraryVo.setVersionList(versionVos);
            }
        }
        List<ModelLibraryVo> libraryVoList = libraryVos.stream()
                .filter(e -> CollectionUtil.isNotEmpty(e.getVersionList()))
                .collect(Collectors.toList());
        return libraryVoList;
    }

    @Override
    public ModelLibraryConfig getConfig(Long libraryId) {
        String localPath = getModuleLibraryLocalPath(libraryId);

        Path path = Paths.get(localPath, "model.vconfig");
        if (!Files.exists(path)) {
            return null;
        }

        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        try {
            return mapper.readValue(path.toFile(), ModelLibraryConfig.class);
        } catch (IOException e) {
            log.error("模型库配置读取失败", e);
            throw new ServiceException("模型库配置读取失败");
        }
    }

    @Override
    public void setConfig(Long libraryId, ModelLibraryConfig config) {
        String localPath = getModuleLibraryLocalPath(libraryId);

        Path path = Paths.get(localPath, "model.vconfig");
        if (!Files.exists(path)) {
            try {
                Files.createFile(path);
            } catch (IOException e) {
                log.error("模型库配置文件创建失败", e);
                throw new ServiceException("模型库配置保存失败");
            }
        }

        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        try {
            mapper.writeValue(path.toFile(), config);
        } catch (IOException e) {
            log.error("模型库配置保存失败", e);
            throw new ServiceException("模型库配置保存失败");
        }
    }

    @Override
    public List<CategoryModelCount> getCategoryModelCount(Long libraryId, String path) {
        ModelCategoryForm currentCategory = modelCategoryFormService.getClassificationByShowPath(path, libraryId);
        Long currentCategoryLevel = currentCategory.getCurrentLevel();

        LambdaQueryWrapper<ModelCategoryForm> categoriesQuery = Wrappers.<ModelCategoryForm>lambdaQuery()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getCurrentLevel, currentCategoryLevel + 1)
                .likeRight(ModelCategoryForm::getShowPath, path);
        List<ModelCategoryForm> categories = modelCategoryFormService.list(categoriesQuery);

        List<CategoryModelCount> categoryModelCounts = new ArrayList<>();
        // TODO: 可以优化吗?
        for (ModelCategoryForm category : categories) {
            String categoryName = category.getCategoryName();
            LambdaQueryWrapper<ParaModule> query = Wrappers.<ParaModule>lambdaQuery().
                    eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode()).
                    eq(ParaModule::getLibraryId, libraryId).
                    likeRight(ParaModule::getClassification, path + "." + categoryName);
            Integer count = paraModuleMapper.selectCount(query);
            categoryModelCounts.add(new CategoryModelCount(categoryName, count));
        }

        return categoryModelCounts;
    }

    @Override
    public void saveAntennaPattern(AntennaPatternAddForm antennaPatternAddForm) throws IOException {
        ModelLibrary modelLibrary = validateExist(antennaPatternAddForm.getLibraryId());
        String localPath = modelLibrary.getLocalPath();
        String jsonString = JSONObject.toJSONString(antennaPatternAddForm);

        String fileName = buildAntennaPatternFileName(antennaPatternAddForm.getPlatformType(), antennaPatternAddForm.getComponentName());
        Path path = Paths.get(localPath, ANTENNA_PATTERN, fileName);

        // 不存在创建
        if (!FileUtil.exist(path.toAbsolutePath().toString())) {
            FileUtil.touch(path.toAbsolutePath().toString());
        }
        Files.write(path, jsonString.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public AntennaPatternVO getAntennaPattern(Long libraryId, String platformType, String componentName) throws IOException {
        String fileName = buildAntennaPatternFileName(platformType, componentName);
        ModelLibrary modelLibrary = validateExist(libraryId);
        String localPath = modelLibrary.getLocalPath();
        Path path = Paths.get(localPath, ANTENNA_PATTERN, fileName);
        if (!FileUtil.exist(path.toAbsolutePath().toString())) {
            return null;
        }
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(path.toFile(), AntennaPatternVO.class);
    }

    private String buildAntennaPatternFileName(String platformType, String componentName) {
        return platformType + "_" + componentName + ".json";
    }

    private ModelLibrary validateExist(Long libraryId) {
        ModelLibrary modelLibrary = getById(libraryId);
        if (ObjectUtil.isNull(modelLibrary)) {
            throw new ServiceException("模型库不存在");
        }
        return modelLibrary;
    }

}
