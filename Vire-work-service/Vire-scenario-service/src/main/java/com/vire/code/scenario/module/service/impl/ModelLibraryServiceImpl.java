package com.vire.code.scenario.module.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.LineHandler;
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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.utils.*;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.config.CustomerLockExecutor;
import com.vire.code.scenario.module.constant.GlobalConst;
import com.vire.code.scenario.module.entity.convert.para.IParaModuleConvert;
import com.vire.code.scenario.module.entity.dto.ComponentInfo;
import com.vire.code.scenario.module.entity.dto.IntegrationModelCategoryDto;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import com.vire.code.scenario.module.entity.form.AntennaPatternAddForm;
import com.vire.code.scenario.module.entity.form.CopyAddForm;
import com.vire.code.scenario.module.entity.form.ModelTreeForm;
import com.vire.code.scenario.module.entity.form.ResourceAddForm;
import com.vire.code.scenario.module.entity.form.para.ParaSaveModelLibrary;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.entity.vo.*;
import com.vire.code.scenario.module.enums.*;
import com.vire.code.scenario.module.feign.IntegrateFeignClient;
import com.vire.code.scenario.module.feign.IntegrateModelCategoryFeign;
import com.vire.code.scenario.module.feign.IntegrationModelExportReq;
import com.vire.code.scenario.module.mapper.ModelLibraryMapper;
import com.vire.code.scenario.module.mapper.ParaModuleJsonMapper;
import com.vire.code.scenario.module.mapper.ParaModuleMapper;
import com.vire.code.scenario.module.service.*;
import com.vire.code.scenario.module.utils.*;
import com.vire.code.scenario.scenario.entity.dto.ModelLibraryConfig;
import com.vire.code.scenario.scenario.mapper.ScenarioLibraryLinkMapper;
import com.vire.code.scenario.module.service.IModelVersionService;
import com.vire.code.scenario.scenario.utils.LibraryEncryptor;
import com.vire.code.utils.BaseUtils;
import com.vire.code.utils.RegexUtils;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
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
import java.util.concurrent.Future;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private IModelVersionService modelVersionService;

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

            try (Stream<Path> stream = Files.walk(outFile.toPath())) {
                Optional<Path> setupFile = stream.filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().equalsIgnoreCase(ModelLibraryUtil.SET_UP_FILE_NAME))
                        .min(Comparator.comparingInt(p -> outFile.toPath().relativize(p).getNameCount()));
                if (!setupFile.isPresent()) {
                    throw new ServiceException("模型库根目录下不存在setup.txt文件");
                }
                dirPath = setupFile.get().getParent().toAbsolutePath().normalize().toFile().getAbsolutePath();
            }

            FileUtils.copyDirectory(new File(dirPath), new File(localPath));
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
     */
    private void initModelLibrary(Long libraryId, String libraryUniqueId, String dirPath, String localPath) {
        String outputDir = Paths.get(dirPath).getParent().toAbsolutePath().toString();
        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start("模型库解析入库");

            // 处理模型库中带的体系信息和描述信息
            List<LibraryModelInfoImport> platformDescriptionList = dealPlatformCategoryInfoAndDescriptionInModelLibraryDir(dirPath, libraryId, libraryUniqueId);

            String jsonFilePath = ModelLibraryImportUtil.getModelLibraryJsonFile(dirPath);
            // 处理引擎返回的Json文件
            paraModuleService.dealModelFromModelLibrary(jsonFilePath, libraryId, libraryUniqueId, localPath, platformDescriptionList);
            stopWatch.stop();
            LOGGER.info("模型库解析入库完成, 耗时{}", stopWatch.getTotalTimeSeconds());

            LOGGER.info("模型库导入完成");
        } catch (Exception e) {
            log.error("模型库导入失败", e);
            throw e;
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
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<LibraryModelInfoImport> dealPlatformCategoryInfoAndDescriptionInModelLibraryDir(String modelLibraryDir, Long libraryId, String libraryUniqueId) {
        // 处理体系文件
        String systemFilePath = Paths.get(modelLibraryDir, GlobalConst.SYSTEM_FILE_PATH).toAbsolutePath().toString();
        if (!FileUtil.exist(systemFilePath)) {
            // 就直接使用当前的描述文件
        } else {
            // 删除旧的平台分类体系
            ModelCategoryForm updateCategory = new ModelCategoryForm();
            updateCategory.setIsDeleted(CommonConstants.TRUE);
            modelCategoryFormService.update(updateCategory, new LambdaQueryWrapper<ModelCategoryForm>()
                    .eq(ModelCategoryForm::getLibraryId, libraryId)
                    .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                    .like(ModelCategoryForm::getEnginePath, "实体模型.平台模型."));
            // 使用体系文件中的体系文件
            Map<String, Object> categoryDescriptionMap = YamUtil.readYaml(systemFilePath);
            modelCategoryFormService.saveSystemCategory(categoryDescriptionMap, libraryId, libraryUniqueId);
        }

        return getPlatformDescriptionInfoList(modelLibraryDir, libraryId, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<LibraryModelInfoImport> dealPlatformCategoryInfoAndDescriptionInModelLibraryDirWhenImport(String modelLibraryDir, Long libraryId, String libraryUniqueId, StringBuilder warnMsg) {
        // 处理体系文件
        String systemFilePath = Paths.get(modelLibraryDir, GlobalConst.SYSTEM_FILE_PATH).toAbsolutePath().toString();
        if (!FileUtil.exist(systemFilePath)) {
            // 就直接使用当前的描述文件
        } else {
            // 只新增不存在的分类
            Map<String, Object> categoryDescriptionMap = YamUtil.readYaml(systemFilePath);
            modelCategoryFormService.saveSystemCategoryWhenImport(categoryDescriptionMap, libraryId, libraryUniqueId);
        }

        return getPlatformDescriptionInfoList(modelLibraryDir, libraryId, warnMsg);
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

    public List<LibraryModelInfoImport> getPlatformDescriptionInfoList(String modelLibraryDir, Long libraryId, StringBuilder warnMsg) {
        // 处理平台描述文件
        String platformDescriptionFilePath = Paths.get(modelLibraryDir, GlobalConst.DESCRIPTION_FILE_PATH).toAbsolutePath().toString();
        if (!FileUtil.exist(platformDescriptionFilePath)) {
            return getPlatformDescriptionInfoListFromRst(modelLibraryDir, libraryId, warnMsg);
        }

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

    public List<LibraryModelInfoImport> getPlatformDescriptionInfoListFromRst(String modelLibraryDir, Long libraryId, StringBuilder warnMsg) {
        List<LibraryModelInfoImport> infoList = new ArrayList<>();

        Collection<File> files = FileUtils.listFiles(new File(modelLibraryDir), null, true);
        for (File file : files) {
            if (!file.getPath().endsWith(".rst")) {
                continue;
            }

            try {
                Map<String, String> map = readToMap(Files.newInputStream(file.toPath()));
                if (!map.containsKey("一级分类")) {
                    continue;
                }

                LibraryModelInfoImport info = new LibraryModelInfoImport();
                info.setModelClassification(map.getOrDefault("一级分类", ""));
                info.setModelTypeFir(map.getOrDefault("二级分类", ""));
                info.setModelTypeSec(map.getOrDefault("三级分类", ""));
                info.setDescribed(map.getOrDefault("模型描述", ""));
                info.setSimilarityTotal(map.getOrDefault("模型可信度", ""));
                info.setState(map.getOrDefault("国别", ""));
                info.setModule(map.getOrDefault("模型名称", ""));
                info.setSymbol("");

                String imageDirStr = map.get("图片目录");
                if (imageDirStr != null) {
                    Path imageDirPath = file.getParentFile().toPath().resolve(imageDirStr);
                    Collection<File> imageFiles = FileUtils.
                            listFiles(imageDirPath.toFile(), new String[]{"png", "jpg", "jpeg", "gif"}, true);
                    if (CollectionUtil.isNotEmpty(imageFiles)) {
                        imageFiles.stream().findFirst().ifPresent(image -> {
                            String name = uploadImage(info.getModelClassification(), image, warnMsg);
                            info.setImage(name);
                        });
                    }
                }

                String platformEnginePath = ModelCategoryEnum.ENTITY.getMsg() + "." + ModelCategoryEnum.MODEL.getMsg();
                info.setClassification(dealClassification(info,
                        modelCategoryFormService.getShowClassification(platformEnginePath, libraryId)
                ));

                infoList.add(info);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return infoList;
    }

    public static final String LINE_REGEX = "^\\.\\.\\s+\\|([^\\|]+)\\|\\s+replace::\\s+([^\\r\\n]+)$";

    public static Map<String, String> readToMap(InputStream is) {
        HashMap<String, String> map = new HashMap<>();
        Pattern pattern = Pattern.compile(LINE_REGEX);
        IoUtil.readUtf8Lines(is, (LineHandler) line -> {
            List<String> allGroups = RegexUtils.getAllGroups(pattern, line);
            if (allGroups.size() == 3) {
                map.put(allGroups.get(1), allGroups.get(2));
            }
        });
        return map;
    }

    private String uploadImage(String category, File imageFile, StringBuilder warnMsg) {
        ResourceAddForm addForm = new ResourceAddForm();

        try (InputStream input = Files.newInputStream(imageFile.toPath())) {
            MultipartFile multipartFile = new MockMultipartFile("files",
                    FilenameUtils.getName(imageFile.getName()),
                    "application/zip", input);

            addForm.setType(ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode());
            addForm.setCategory("实体模型.平台模型." + category);
            addForm.setFile(new MultipartFile[]{multipartFile});
            Resource resource = resourceService.addSingleResource(addForm, LoginUtil.currentUserId());

            return resource.getName();
        } catch (Exception e) {
            if (e instanceof ServiceException && StringUtils.contains(e.getMessage(), "资源重复")) {
                if (warnMsg != null) {
                    warnMsg.append("模型图片（").append(FilenameUtils.getBaseName(imageFile.getName())).append("）重名，使用图片库中的图片");
                }
                return FilenameUtils.getBaseName(imageFile.getName());
            }
            throw new RuntimeException(e);
        }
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
            Long libraryId = addModelLibrary.getId();

            ModelLibrary old = getById(libraryId);
            if (old == null) {
                throw new ServiceException("修改的模型库不存在");
            }

            ModelLibrary library = BeanUtil.copyProperties(addModelLibrary, ModelLibrary.class);
            updateById(library);
            return library;
        }

        String uniqueId = UUID.fastUUID().toString(true);

        // 新建一个空目录作为项目库本地目录
        String nameEn = addModelLibrary.getNameEn();
        String outputDir = LocalCacheUtil.obtainModelLibraryCacheRandomPath();
        String libraryRootPath = Paths.get(outputDir, nameEn).toAbsolutePath().toString();

        // 建立模型库
        ModelLibrary library = BeanUtil.copyProperties(addModelLibrary, ModelLibrary.class);
        library.setIsCommon(isCommon);
        library.setUniqueId(uniqueId);
        library.setLocalPath(libraryRootPath);
        save(library);

        // 加入版本表
        Long versionId = modelVersionService.initialModelVersion(library.getId(),libraryRootPath);
        library.setVersionId(versionId);
        updateById(library);

        // 初始化模型库里的分类体系
        modelCategoryFormService.initModelCategory(library.getId(), library.getUniqueId());

        return library;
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
        ModelLibrary originLibrary = getById(originLibraryId);
        if (Objects.isNull(originLibrary) || CommonConstants.TRUE.equals(originLibrary.getIsDelete())) {
            throw new ServiceException("模型库不存在");
        }
        String originLocalPath = getModuleLibraryLocalPath(originLibraryId);
        String originLibraryUniqueId = originLibrary.getUniqueId();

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
        // 将originLocalPath指定的版本的数据拷贝至libraryRootPath目录

        // 建立模型库
        library.setLocalPath(libraryRootPath);
        save(library);

        // 进行业务数据的拷贝
        copyBusinessData(originLibraryUniqueId, library.getId(), library.getUniqueId());
        // 刷新libraryId和modelId
        refreshBusinessId(library.getId(), library.getUniqueId());
    }

    private void copyBusinessData(String libraryUniqueId, Long targetLibraryId, String targetUniqueId) {
        Map<String, String> uniqueIdMap = new HashMap<>();
        List<ParaModule> moduleList = this.baseMapper.findModel(libraryUniqueId);
        moduleList.forEach(a -> {
            a.setId(null);
            a.setLibraryId(targetLibraryId);
            a.setLibraryUniqueId(targetUniqueId);
            String uniqueId = UUID.randomUUID().toString(true);
            uniqueIdMap.put(a.getUniqueId(), uniqueId);
            a.setUniqueId(uniqueId);
            a.setIsDeleted(ParaModuleIsDeletedEnum.NO.getCode());
        });
        paraModuleService.saveBatch(moduleList);
        moduleList = null; // help gc

        // 更新模型JSON数据
        List<ParaModuleJson> jsonList = this.baseMapper.findModelJson(libraryUniqueId);
        jsonList.forEach(json -> {
            json.setId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            String modelUniqueId = json.getModelUniqueId();
            json.setModelUniqueId(uniqueIdMap.get(modelUniqueId));
            json.setLibraryUniqueId(targetUniqueId);
        });
        paraModuleJsonService.saveBatch(jsonList);
        jsonList = null; // help gc

        List<BehaviorProcessorMap> behaviorProcessorMapList = this.baseMapper.findBehaviorProcessorMap(libraryUniqueId);
        behaviorProcessorMapList.forEach(json -> {
            json.setId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            String modelUniqueId = json.getModelUniqueId();
            json.setModelUniqueId(uniqueIdMap.get(modelUniqueId));
            json.setLibraryUniqueId(targetUniqueId);
            json.setLibraryId(targetLibraryId);
        });
        behaviorProcessorMapService.saveBatch(behaviorProcessorMapList);
        behaviorProcessorMapList = null;

        List<BehaviorNode> behaviorNodeList = this.baseMapper.findBehaviorNode(libraryUniqueId);
        behaviorNodeList.forEach(json -> {
            json.setId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            json.setLibraryId(targetLibraryId);
            json.setLibraryUniqueId(targetUniqueId);
        });
        behaviorNodeService.saveBatch(behaviorNodeList);
        behaviorNodeList = null;

        List<ModelCategoryForm> modelCategoryFormList = this.baseMapper.findModelCategoryForm(libraryUniqueId);
        modelCategoryFormList.forEach(json -> {
//            json.setCategoryId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            json.setLibraryId(targetLibraryId);
            json.setLibraryUniqueId(targetUniqueId);
        });
        modelCategoryFormService.saveModelCategoryList(modelCategoryFormList);
//        modelCategoryFormService.saveBatch(modelCategoryFormList);
        modelCategoryFormList = null;

        List<ModelLiteratureMap> modelLiteratureMapList = this.baseMapper.findModelLiteratureMap(libraryUniqueId);
        modelLiteratureMapList.forEach(json -> {
            json.setId(null);
            json.setIsDeleted(CommonConstants.FALSE);
            String modelUniqueId = json.getModelUniqueId();
            json.setModelUniqueId(uniqueIdMap.get(modelUniqueId));
            json.setLibraryUniqueId(targetUniqueId);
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
        return library.getLocalPath();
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

                // 查找当前系统使用的动态库
                List<String> dllFiles = new ArrayList<>();
                File pluginDllDir = Paths.get(dllPathStr, name, "dll").toFile();
                FileUtil.walkFiles(pluginDllDir, file -> {
                    String name1 = file.getName();
                    if (NativeLibraryPathUtil.isCurrentPlatformLibrary(name1)) {
                        dllFiles.add(Paths.get(file.getAbsolutePath()).toString().substring(pluginDllDir.getAbsolutePath().length() + 1));
                    }
                });
                if (CollectionUtil.isEmpty(dllFiles)) {
                    throw new ServiceException("未找到动态库文件");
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
    }

    @Override
    public void clearIntegrationModel(Long libraryId) {

        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        ModelLibrary library = getById(libraryId);
        if (Objects.isNull(library)) {
            throw new ServiceException("模型库不存在");
        }

        // 删除集成模型
        List<ParaModule> paraModules = paraModuleService.list(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getLibraryId, libraryId)
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .eq(ParaModule::getIsIntegration, CommonConstants.TRUE));
        if (CollectionUtil.isNotEmpty(paraModules)) {
            paraModuleService.deleteModels(libraryId, paraModules);
        }

        // 删除集成模型的分类
        List<ModelCategoryForm> categories = modelCategoryFormService.list(new LambdaQueryWrapper<ModelCategoryForm>()
                .eq(ModelCategoryForm::getLibraryId, libraryId)
                .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                .eq(ModelCategoryForm::getIsIntegration, CommonConstants.TRUE));
        if (CollectionUtil.isNotEmpty(categories)) {
            paraModuleService.deleteIntegrationNativeInModelLibraryLocalDir(libraryId, categories);
        }

        clearIntegrationModelDir(libraryId);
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

    @Override
    public List<ModelLibraryVo> listAll() {
        // 按模型库名称排序
        LambdaQueryWrapper<ModelLibrary> queryWrapper = new LambdaQueryWrapper<ModelLibrary>()
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .and(a -> a.eq(ModelLibrary::getIsCommon, 1).or().eq(ModelLibrary::getCreatedBy, LoginUtil.currentUserId()))
                .orderByAsc(ModelLibrary::getName);
        List<ModelLibrary> list = list(queryWrapper);

        Map<String, Integer> orderMap = new HashMap<>();
        orderMap.put("示例模型库", 0);
        list.sort((o1, o2) -> {
            int oa = orderMap.getOrDefault(o1.getName(), Integer.MAX_VALUE);
            int ob = orderMap.getOrDefault(o2.getName(), Integer.MAX_VALUE);
            return Integer.compare(oa, ob);
        });

        List<ModelLibraryVo> libraryVos = BeanUtil.copyToList(list, ModelLibraryVo.class);
        return libraryVos;
    }

    @Override
    public List<ModelLibraryVo> listWithVersion() {
        List<ModelLibraryVo> libraryVos = listAll();
        // TODO: 临时代码，待前端调整后移除
        // ***********************************************
        for (ModelLibraryVo libraryVo : libraryVos) {
            List<ModelLibraryVersionVo> versions = new ArrayList<>();
            ModelLibraryVersionVo version = new ModelLibraryVersionVo();
            version.setId(1L);
            version.setName("v1.0.0");
            versions.add(version);
            libraryVo.setVersionList(versions);
        }
        // ***********************************************
        return libraryVos;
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

    @Override
    public ModelLibrary getModuleLibraryByName(String modelName) {
        LambdaQueryWrapper<ModelLibrary> queryWrapper = Wrappers.lambdaQuery(ModelLibrary.class)
                .eq(ModelLibrary::getName, modelName)
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE);
        ModelLibrary modelLibrary = getOne(queryWrapper);
        if (ObjectUtil.isNull(modelLibrary)) {
            throw new ServiceException("模型库不存在");
        }
        return modelLibrary;
    }

    private String buildAntennaPatternFileName(String platformType, String componentName) {
        return platformType + "_" + componentName + ".json";
    }

    @Override
    public ModelLibrary validateExist(Long libraryId) {
        ModelLibrary modelLibrary = getById(libraryId);
        if (ObjectUtil.isNull(modelLibrary)) {
            throw new ServiceException("模型库不存在");
        }
        return modelLibrary;
    }

}
