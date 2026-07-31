package com.vire.code.scenario.module.service.impl;

import cn.hutool.cache.impl.TimedCache;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ConcurrentHashSet;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.LineHandler;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.google.common.collect.Lists;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.para.MinioFileInfoGetRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.*;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.BaseException;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.constant.GlobalConst;
import com.vire.code.scenario.module.entity.aggregation.para.ParaModuleInfoAggregation;
import com.vire.code.scenario.module.entity.convert.para.IParaModuleConvert;
import com.vire.code.scenario.module.entity.dto.ComponentInfo;
import com.vire.code.scenario.module.entity.dto.ParaModuleInfo;
import com.vire.code.scenario.module.entity.dto.PlatformInfo;
import com.vire.code.scenario.module.entity.excel.LibraryModelInfoImport;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.form.para.ParaModuleAddForm;
import com.vire.code.scenario.module.entity.form.para.ParaModuleForm;
import com.vire.code.scenario.module.entity.form.para.ParaModuleInfoEditForm;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.entity.vo.*;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleInfoAggregationVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleParametersVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.scenario.module.enums.*;
import com.vire.code.scenario.module.mapper.ParaModuleJsonMapper;
import com.vire.code.scenario.module.mapper.ParaModuleMapper;
import com.vire.code.scenario.module.service.*;
import com.vire.code.scenario.module.utils.*;
import com.vire.code.scenario.scenario.entity.dto.ModelLibraryConfig;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.LibraryEncryptor;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItem;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.vire.code.scenario.module.constant.GlobalConst.DEFAULT_OTHER_PLATFORM_CATEGORY;
import static com.vire.code.scenario.module.service.impl.ModelMetaInfoServiceImpl.fillThreeDimensionBaseInfo;

/**
 * @author
 * @create 2021-10-09 09:30:08
 * @describe 参数模型信息服务实现类
 */
@Service
@Slf4j
@Transactional(rollbackFor = Exception.class)
public class ParaModuleServiceImpl extends ServiceImpl<ParaModuleMapper, ParaModule> implements IParaModuleService {

    @Autowired
    private IParaModuleConvert paraModuleConvert;

    @Autowired
    private IRecentAccessModuleService recentAccessModuleService;

    @Autowired
    private InnerUserFeign userFeign;

    @Autowired
    private IModelMetaInfoService modelMetaInfoService;

    @Autowired
    private ParaModuleJsonMapper paraModuleJsonMapper;

    @Autowired
    private PlatformCacheService platformCacheService;

    @Autowired
    private IParaModuleJsonService paraModuleJsonService;

    @Autowired
    private IBehaviorProcessorMapService behaviorProcessorMapService;

    @Autowired
    private IBehaviorNodeService behaviorNodeService;

    @Autowired
    @Lazy
    private IModelLibraryService modelLibraryService;

    @Autowired
    private IModelCategoryFormService modelCategoryFormService;

    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private NativeCacheService nativeCacheService;

    @Autowired
    private IModelLiteratureMapService modelLiteratureMapService;

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private LibraryEncryptor libraryEncryptor;

    private static final String MODEL_LIBRARY_SAVE_LOCK_PREFIX = "ModelLibrarySave-";

    private static final String MODEL_EXPORT_KEY = "ModelExport";

    private static final ExecutorService MODEL_PARSE_EXECUTOR_SERVICE = Executors.newFixedThreadPool(10);

    // 10分钟的超时时间
    private static final TimedCache<String, String> MODEL_PARSE_CACHE = new TimedCache<String, String>(10 * 60 * 1000);
    public static final String MODEL_PARSE_PREFIX = "ModelParse";

    static {
        // 设置过期监听
        MODEL_PARSE_CACHE.setListener((key, value) -> {
            removeParseModelCache(key);
        });
    }

    @Autowired
    private MinioFeignClient minioFeignClient;

    /**
     * 根据ID获取模型具体信息
     *
     * @param id 模型ID
     * @return java.util.List<com.vire.code.entity.vo.para.ParaModuleInfoAggregationVo>
     * @author vire
     * @date 2021/10/9 17:03
     */
    @Override
    public ParaModuleInfoAggregationVo getParaModuleById(Long id, Long userId) {
        ParaModule paraModule = this.getById(id);
        if (Objects.isNull(paraModule) || ParaModuleIsDeletedEnum.YES.getCode().equals(paraModule.getIsDeleted())) {
            throw new ServiceException("未找到模型");
        }

        //模型
        ParaModuleInfoAggregation paraModules = new ParaModuleInfoAggregation();
        paraModules.setParaModule(paraModule);
        //转换对象
        ParaModuleInfoAggregationVo paraModuleInfoAggregationVo = paraModuleConvert.toParaModuleInfoAggregationVo(paraModules);
        //处理树形
        getParaParameterTree(paraModuleInfoAggregationVo);

        addRecentAccess(id, userId);

        return paraModuleInfoAggregationVo;
    }

    /**
     * 处理父子级参数
     *
     * @param
     * @return
     * @author tangfh
     * @date 2024/4/30 17:09
     */
    private static void getParaParameterTree(ParaModuleInfoAggregationVo paraModuleInfoAggregationVo) {
        if (Objects.nonNull(paraModuleInfoAggregationVo) && !CollectionUtils.isEmpty(paraModuleInfoAggregationVo.getModuleParameters())) {
            List<ParaModuleParametersVo> moduleParameters = paraModuleInfoAggregationVo.getModuleParameters();
            List<ParaModuleParametersVo> trees = new ArrayList<>();
            for (ParaModuleParametersVo treeNode : moduleParameters) {
                if (StringUtils.isEmpty(treeNode.getParamLevel())) {
                    trees.add(findChildren(treeNode, moduleParameters, ""));
                }
            }
            paraModuleInfoAggregationVo.setModuleParameters(trees);
        }
    }

    /**
     * 寻找参数子集
     *
     * @param treeNode
     * @param treeNodes
     * @param basePath
     * @return com.vire.code.entity.vo.para.ParaModuleParametersVo
     * @author tangfh
     * @date 2024/3/27 16:35
     */
    public static ParaModuleParametersVo findChildren(ParaModuleParametersVo treeNode, List<ParaModuleParametersVo> treeNodes, String basePath) {
        if (!StringUtils.isEmpty(basePath)) {
            basePath = basePath + "." + treeNode.getName();
        } else {
            basePath = treeNode.getName();
        }
        for (ParaModuleParametersVo it : treeNodes) {
            if (basePath.equals(it.getParamLevel())) {
                if (treeNode.getChildren() == null) {
                    treeNode.setChildren(new ArrayList<>());
                }
                treeNode.add(findChildren(it, treeNodes, treeNode.getName()));
            }
        }
        return treeNode;
    }


    @Override
    public ResultPage<ParaModuleVo> modelList(ParaModuleListForm modelQuery) {
        // 按平台类型在前, 组件类型在后
        // 平台内部再根据类型进行排序
        // modelQuery:category 传值[平台模型、组件模型]
        // 忽略武器平台和其他组件.天线模式
        ResultPage<ParaModuleVo> resultPage;
        List<ParaModule> list;
        String category = modelQuery.getCategory();
        if ("行为模型".equals(category)) {
            if (StringUtils.isNotBlank(modelQuery.getSelect())) {
                modelQuery.setSelect(modelQuery.getSelect().toLowerCase());
            }
            Page<BehaviorProcessorMap> page = this.baseMapper.searchBehaviorMapByPage(modelQuery.page(BehaviorProcessorMap.class).setOptimizeCountSql(false), modelQuery);
//            Page<BehaviorProcessorMap> page = behaviorProcessorMapService.page(modelQuery.page(BehaviorProcessorMap.class), behaviorProcessorMapLambdaQueryWrapper);
            resultPage = ResultPage.fromPage(page, ParaModuleVo.class);
            List<BehaviorProcessorMap> records = page.getRecords();
            if (CollectionUtil.isNotEmpty(records)) {
                Map<String, ParaModuleJson> jsonMap = new HashMap<>();
                if (modelQuery.isWithDetail()) {
                    jsonMap.putAll(paraModuleJsonService.listByModuleIds(records.stream().map(BehaviorProcessorMap::getProcessorId).collect(Collectors.toSet()))
                            .stream().collect(Collectors.toMap(ParaModuleJson::getModelUniqueId, a -> a, (a1, a2) -> a2)));
                }
                Map<String, BehaviorNode> behaviorNodeMap = behaviorNodeService.infoMap(modelQuery.getLibraryId());
                List<ParaModuleVo> data = records.stream().map(behaviorProcessorMap -> {
                    ParaModuleVo paraModuleVo = new ParaModuleVo();
                    paraModuleVo.setId(behaviorProcessorMap.getId());
                    paraModuleVo.setModule(behaviorProcessorMap.getBehaviorName());
                    String modelUniqueId = behaviorProcessorMap.getModelUniqueId();
                    ParaModuleJson paraModuleJson = jsonMap.get(modelUniqueId);
                    if (Objects.nonNull(paraModuleJson)) {
                        paraModuleVo.setTrees(constructTree(paraModuleJson, behaviorNodeMap));
                    }
                    return paraModuleVo;
                }).collect(Collectors.toList());
                resultPage.setData(data);
            }
        } else {
            // 从模型库中查询模型
            if (StrUtils.isNotBlank(modelQuery.getSelect())) {
                modelQuery.setSelect(modelQuery.getSelect().toLowerCase());
            }
            Page<ParaModule> page = this.baseMapper.searchByPage(modelQuery.page(ParaModule.class).setOptimizeCountSql(false), modelQuery);
            resultPage = ResultPage.fromPage(page, ParaModuleVo.class);
            list = page.getRecords();
            if (CollectionUtil.isNotEmpty(list)) {
                // 已填充过模型信息
                List<ParaModuleVo> paraModuleVos = fillInfo(list);
                resultPage.setData(paraModuleVos);
            }
        }
        return resultPage;
    }

    /**
     * 行为映射ID
     *
     * @param behaviorMapId
     * @return
     */
    @Override
    public BehaviorVo behaviorDetail(Long behaviorMapId) {
        BehaviorVo behaviorVo = new BehaviorVo();
        BehaviorProcessorMap behaviorProcessorMap = behaviorProcessorMapService.getById(behaviorMapId);
        if (Objects.isNull(behaviorProcessorMap) || CommonConstants.TRUE.equals(behaviorProcessorMap.getIsDeleted())) {
            throw new ServiceException("行为模型不存在");
        }
        behaviorVo.setId(behaviorProcessorMap.getId());
        behaviorVo.setProcessorId(behaviorProcessorMap.getProcessorId());
        behaviorVo.setProcessorName(behaviorProcessorMap.getProcessorName());

        ParaModuleJson processorModuleJson = paraModuleJsonService.getByModuleId(behaviorProcessorMap.getProcessorId());
        if (Objects.isNull(processorModuleJson)) {
            throw new ServiceException("行为模型不存在");
        }
        behaviorVo.setTrees(constructTree(processorModuleJson, behaviorNodeService.infoMap(behaviorProcessorMap.getLibraryId())));
        return behaviorVo;
    }

    private List<JSONObject> constructTree(ParaModuleJson processorModuleJson, Map<String, BehaviorNode> behaviorNodeMap) {

        String detail = processorModuleJson.getDetail();
        JSONObject behaviorTree = JSON.parseObject(detail).getJSONObject("behaviorTree");
        behaviorTree.put("parentId", "");
        behaviorTree.put("id", "0");

        List<JSONObject> tmpList = new ArrayList<>();
        tmpList.add(behaviorTree);
        List<JSONObject> trees = new ArrayList<>();
        while (CollectionUtil.isNotEmpty(tmpList)) {
            List<JSONObject> targetList = new ArrayList<>();
            for (JSONObject tmp : tmpList) {
                String type = tmp.getString("type");
                if (StringUtils.isBlank(type)) {
                    continue;
                }

                JSONObject jsonObject = new JSONObject();
                jsonObject.put("name", tmp.getString("name"));
                jsonObject.put("type", type);
                jsonObject.put("id", tmp.getString("id"));
                jsonObject.put("parentId", tmp.getString("parentId"));

                if (BehaviorTypeEnum.BEHAVIOR.getMsg().equals(type)) {
                    BehaviorNode behaviorNode = behaviorNodeMap.get(tmp.getString("name"));
                    if (Objects.nonNull(behaviorNode)) {
                        String behaviorNodeDetail = behaviorNode.getDetail();
                        if (StringUtils.isNotBlank(behaviorNodeDetail)) {
                            jsonObject.put("scriptVariable", JSON.parseObject(behaviorNodeDetail).getJSONArray("scriptVariables"));
                        }
                    }
                }

                trees.add(jsonObject);

                JSONArray children = tmp.getJSONArray("children");
                if (Objects.nonNull(children) && !children.isEmpty()) {
                    for (int i = 0; i < children.size(); i++) {
                        JSONObject child = children.getJSONObject(i);
                        child.put("parentId", tmp.getString("id"));
                        child.put("id", tmp.getString("id") + "-" + i);
                        targetList.add(child);
                    }
                }
            }
            tmpList = targetList;
        }
        return trees;
    }

    /**
     * 保存模型
     * 1.校验参数
     * 2.统一处理模型时间
     * 3.判断是否为同一版本
     * 3.1如果版本号相同,则修改模型
     * 3.2如果版本号不同,则新增模型版本
     *
     * @param paraModuleEditForm
     * @return java.lang.Boolean
     * @author tangfh
     * @date 2024/4/30 16:16
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePara(String randomId, ParaModuleInfoEditForm paraModuleEditForm, Long userId) {
        ParaModuleForm paraModuleForm = paraModuleEditForm.getParaModuleForm();
        //1.校验参数
        Long platformModelId = paraModuleForm.getId();
        ParaModule paraModuleOld = this.getById(platformModelId);
        if (Objects.isNull(paraModuleOld)) {
            throw new BaseException(SystemErrorType.ARGUMENT_NOT_VALID, "模型id传参错误");
        }
        // 判重时增加模型库ID，允许不同模型库中含有相同名称的模型
        Long libraryId = paraModuleOld.getLibraryId();

        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        ModelLibrary library = modelLibraryService.checkLibrary(libraryId);
        String libraryUniqueId = library.getUniqueId();

        String platformEnginePath = ModelCategoryEnum.ENTITY.getMsg() + "." + ModelCategoryEnum.MODEL.getMsg();
        String showClassification = modelCategoryFormService.getShowClassification(platformEnginePath, libraryId);
        showClassification = showClassification + "." + paraModuleForm.getClassificationType();
        String classificationCategory = paraModuleForm.getClassificationCategory();
        if (StringUtils.isNotBlank(classificationCategory)) {
            showClassification = showClassification + "." + paraModuleForm.getClassificationCategory();
        }
        String classificationKind = paraModuleForm.getClassificationKind();
        if (StringUtils.isNotBlank(classificationKind)) {
            showClassification = showClassification + "." + paraModuleForm.getClassificationKind();
        }
        paraModuleForm.setClassification(showClassification);

        String module = paraModuleForm.getModule();
        if (modelCategoryFormService.isKeyword(module)) {
            throw new ServiceException("修改的名称不能为内置关键字");
        }

        if (checkDuplicate(module, paraModuleOld.getType(), libraryId, platformModelId)) {
            throw new ServiceException("模型名称重复");
        }
        String described = paraModuleForm.getDescribed();
        if (StringUtils.isNotBlank(described) && described.length() > 300) {
            throw new ServiceException("描述内容超出限制，请限定在300字以内");
        }

        paraModuleForm.setLibraryId(libraryId);


        String commitMsg = "更新平台【" + paraModuleOld.getModule() + "】";
        // 基本信息保存
        saveModelBaseInfo(paraModuleEditForm, LoginUtil.currentUserId());
        // 将保存信息应用至模型文件中
        applyChangesInModelFile(paraModuleForm, paraModuleOld, libraryId, platformModelId);
    }

    /**
     * 将请求中的模型信息应用至模型文件
     *
     * @param paraModuleForm  请求中的模型信息
     * @param paraModuleOld   数据库中的模型信息
     * @param libraryId       模型库ID
     * @param platformModelId 平台ID
     */
    private void applyChangesInModelFile(ParaModuleForm paraModuleForm, ParaModule paraModuleOld,
                                         Long libraryId, Long platformModelId) {
        String newModuleName = paraModuleForm.getModule();
        String newClassification = paraModuleForm.getClassification();
        // 已经是三维模型名称
        String newIcon = paraModuleForm.getResources3d();
        String newSide = paraModuleForm.getSide();

        // 名称、分类、阵营、三维模型未发生修改，不用更新paraModuleJson和模型库文件内容
        if (paraModuleOld.getModule().equals(newModuleName)
                && paraModuleOld.getClassification().equals(newClassification)
                && (Objects.isNull(newSide) || newSide.equals(paraModuleOld.getSide()))
                && (Objects.isNull(newIcon) || newIcon.equals(paraModuleOld.getResources3d()))) {
            return;
        }

        String newEngineClassification = modelCategoryFormService.getEngineClassification(newClassification, libraryId);
        // ParaModuleJson保存
        PlatformInfo platformInfo = platformCacheService.getPlatformInfo(platformModelId);
        platformInfo.getParaModule().setModule(newModuleName);
        platformInfo.getParaModule().setIcon(newIcon);
        platformInfo.getParaModule().setSide(newSide);
        platformInfo.getParaModule().setClassification(newEngineClassification);

        platformCacheService.updateModelComponentCacheToDb(platformInfo, platformModelId);

        // 进行平台模型的名称变更
        String dbRoot = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        String setupFile = Paths.get(dbRoot, "setup.txt").toAbsolutePath().toString();
        if (!FileUtil.exist(setupFile)) {
            throw new ServiceException("模型库setup文件不存在");
        }
        String sourceFile = platformInfo.getParaModule().getSourceFile();
        String backDir = LocalCacheUtil.genLocalCache(cn.hutool.core.lang.UUID.randomUUID().toString(true), dbRoot, sourceFile);

        String tgtPlatType = newModuleName;
        String tgtPlatPath = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();
        // 分类的变更不用同步到模型库文件中
        try {
            // 名称修改
            if (!paraModuleOld.getModule().equals(newModuleName)) {
                PlatformComponentOperUtil.modelNameEditSimple(dbRoot, setupFile, paraModuleOld.getModule(), newModuleName);
            }

            // 三维模型名称变更
            if (Objects.nonNull(newIcon) && !newIcon.equals(paraModuleOld.getResources3d())) {
                upsertPlatformSimpleParam(tgtPlatPath, tgtPlatType, "icon", newIcon);
            }

            // 阵营变更
            if (Objects.nonNull(newSide) && !newSide.equals(paraModuleOld.getSide())) {
                String tmpCode = SideTypeEnum.getCodeByMsg(newSide);
                String tgtParamVal = StringUtils.isBlank(tmpCode) ? "" : tmpCode;
                upsertPlatformSimpleParam(tgtPlatPath, tgtPlatType, "side", tgtParamVal);
            }
        } catch (Throwable e) {
            // 抛出异常前，将文件恢复至未编辑的状态
            String originFile = Paths.get(backDir, sourceFile).toAbsolutePath().toString();
            String targetFile = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();
            FileUtil.copy(originFile, targetFile, true);
            throw e;
        } finally {
            try {
                FileUtil.del(backDir);
            } catch (Exception ignore) {

            }
        }
    }

    /**
     * Updates a simple parameter directly under the target platform block.
     * The native edit API crashes when the parameter does not exist, so this
     * method supports update, insert and delete without calling the native DLL.
     */
    private void upsertPlatformSimpleParam(String filePath, String platformType,
                                           String paramName, String paramValue) {
        List<String> lines = FileUtil.readLines(new File(filePath), StandardCharsets.UTF_8);
        int platformStart = -1;
        int platformEnd = -1;
        int paramIndex = -1;

        for (int i = 0; i < lines.size(); i++) {
            String trimmedLine = lines.get(i).trim();
            if (platformStart < 0) {
                String[] tokens = trimmedLine.split("\\s+");
                if (tokens.length >= 2
                        && "platform_type".equals(tokens[0])
                        && platformType.equals(tokens[1])) {
                    platformStart = i;
                }
                continue;
            }

            if (paramIndex < 0 && isSimpleParamLine(trimmedLine, paramName)) {
                paramIndex = i;
            }
            if ("end_platform_type".equals(trimmedLine)) {
                platformEnd = i;
                break;
            }
        }

        if (platformStart < 0 || platformEnd < 0) {
            throw new ServiceException("模型文件中未找到平台定义: " + platformType);
        }

        String value = paramValue == null ? "" : paramValue.trim();
        if (StringUtils.isBlank(value)) {
            if (paramIndex >= 0) {
                lines.remove(paramIndex);
            }
        } else if (paramIndex >= 0) {
            String originalLine = lines.get(paramIndex);
            lines.set(paramIndex, leadingWhitespace(originalLine) + paramName + " " + value);
        } else {
            lines.add(platformEnd, "   " + paramName + " " + value);
        }

        FileUtil.writeLines(lines, new File(filePath), StandardCharsets.UTF_8);
    }

    private boolean isSimpleParamLine(String line, String paramName) {
        return line.equals(paramName)
                || line.startsWith(paramName + " ")
                || line.startsWith(paramName + "\t");
    }

    private String leadingWhitespace(String line) {
        int index = 0;
        while (index < line.length() && Character.isWhitespace(line.charAt(index))) {
            index++;
        }
        return line.substring(0, index);
    }

    @Override
    public ParaModule checkParaModule(Long platformModelId) {
        ParaModule paraModuleOld = this.getById(platformModelId);
        if (Objects.isNull(paraModuleOld) || ParaModuleIsDeletedEnum.YES.getCode().equals(paraModuleOld.getIsDeleted())) {
            throw new ServiceException("模型不存在");
        }
        return paraModuleOld;
    }

    /**
     * 判断模型名称是否重名
     * 同一类型下模型名称不能重复
     *
     * @param moduleName
     * @param libraryId
     * @return
     */
    @Override
    public boolean checkDuplicate(String moduleName, String type, Long libraryId, Long moduleId) {
        int count = count(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getLibraryId, libraryId)
                .eq(ParaModule::getType, type)
                .eq(ParaModule::getModule, moduleName)
                .ne(Objects.nonNull(moduleId), ParaModule::getId, moduleId)
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode()));
        return count > 0;
    }

    private ParaModule getModuleByName(String moduleName, String type, Long libraryId) {
        List<ParaModule> list = list(new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getLibraryId, libraryId)
                .eq(ParaModule::getModule, moduleName)
                .eq(ParaModule::getType, type)
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode()));
        return CollectionUtil.isEmpty(list) ? null : list.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized Long addPara(ParaModuleAddForm addForm, Long userId) {
        Long libraryId = addForm.getLibraryId();
        List<Long> userIds = Arrays.asList(userId);
        Map<Long, String> userInfoMap = ResultHandleUtil.handle(() -> userFeign.userNameMap(userIds), "获取用户信息失败");
        String userName = userInfoMap.get(userId);
        Long moduleId;

        // 必要时进行模型库插件的加载
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        ModelLibrary library = modelLibraryService.getById(libraryId);
        if (Objects.isNull(library)) {
            throw new ServiceException("模型库不存在");
        }
        String libraryUniqueId = library.getUniqueId();

        // type: 平台/组件
        Integer type = addForm.getType();
        boolean isPlat = GlobalConst.MODEL_TYPE_PLATFORM.equals(type);

        // 模型分类
        String showClassification = addForm.getShowClassification();
        if (StringUtils.isBlank(showClassification)) {
            if (isPlat) {
                String baseEnginePath = ModelCategoryEnum.ENTITY.getMsg() + "." + ModelCategoryEnum.MODEL.getMsg();
                String baseShowClassification = modelCategoryFormService.getShowClassification(baseEnginePath, libraryId);
                showClassification = addForm.toModelMetaInfo(baseShowClassification).getClassification();
            } else {
                // 当是组件类型时, addForm.getClassification()传值示例: 平台部件模型.推进器.刚体六自由度运动组件
                String baseEnginePath = ModelCategoryEnum.ENTITY.getMsg();
                String baseShowClassification = modelCategoryFormService.getShowClassification(baseEnginePath, libraryId);
                showClassification = baseShowClassification + "." + addForm.getClassification();
            }
        }

        // 获取实际的引擎用分类
        String engineClassification = modelCategoryFormService.getEngineClassification(showClassification, libraryId);

        // 模型名称
        String module = addForm.getModule();
        if (modelCategoryFormService.isKeyword(module)) {
            throw new ServiceException("名称不能为内置关键字");
        }

        boolean isIntegration = false;
        ModelCategoryForm modelCategoryForm = null;
        if (!isPlat) {
            // 非平台需要判断是否为集成模型
            Long classificationId = addForm.getClassificationId();
            modelCategoryForm = modelCategoryFormService.getById(classificationId);
            if (Objects.isNull(modelCategoryForm)) {
                throw new ServiceException("模型分类不存在");
            }
            isIntegration = CommonConstants.TRUE.equals(modelCategoryForm.getIsIntegration());
        }

        String localPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        String output = LocalCacheUtil.genModelCommonCacheRandomPath("AddModel");
        FileUtil.mkdir(output);
        try {
            // 生成临时的模型文件 moduleFilePath
            // 避免模型XXX1重命名XXX2后，再次添加模型XXX1，会存在文件冲突，直接不适用模型名称生成文件名称，使用是随机名称
            String moduleFilePath = addForm.getModuleFilePath();
            String fileName;
            if (StringUtils.isBlank(moduleFilePath)) {
                fileName = UUID.fastUUID().toString(true) + ".txt";
                moduleFilePath = Paths.get(output, fileName).toAbsolutePath().toString();
            } else {
                fileName = FilenameUtils.getName(moduleFilePath);
            }
//            if (Pattern.compile("[A-Z_\\-0-9]+").matcher(module).matches()) {
//                fileName = module + ".txt";
//            } else {
//                // 非常规模型名称（中文、特殊字符等）, 文件名随机生成
//                fileName = UUID.fastUUID().toString(true) + ".txt";
//            }

            if (StringUtils.isBlank(addForm.getModuleFilePath())) {
                if (isIntegration) {
                    String[] split = engineClassification.split("\\.");
                    PlatformComponentOperUtil.addIntegrationModel(module, split[split.length - 1], split[split.length - 2], moduleFilePath);
                } else {
                    PlatformComponentOperUtil.addModel(module, engineClassification, moduleFilePath);
                }
            }

            String json = "";
            // 解析模型文件获取挂载关系信息 jsonFile
            String jsonFile = Paths.get(output, "model.json").toAbsolutePath().toString();
            if (isIntegration) {
                ModelImportUtil.parseIntegrationModel(isPlat, module, moduleFilePath, jsonFile);
            } else {
                if (StringUtils.isBlank(addForm.getModuleFilePath())) {
                    ModelImportUtil.parseModel(isPlat, module, moduleFilePath, jsonFile, output);
                } else {
                    json = ModelImportUtil.parseDBALLP(moduleFilePath, false);
                }
            }

            if (StringUtils.isBlank(addForm.getModuleFilePath())) {
                if (!FileUtil.exist(jsonFile)) {
                    log.error("添加模型, 未生成模型json文件，module:{}，classification：{}", module, engineClassification);
                    throw new ServiceException("功能暂未实现");
                }
                json = FileUtil.readString(jsonFile, StandardCharsets.UTF_8);
            }

            JSONObject jsonObject = JSON.parseObject(json);
            if (StringUtils.isNotBlank(addForm.getModuleFilePath())) {
                JSONArray platformTypes = jsonObject.getJSONArray("platformTypes");
                for (Object platformType : platformTypes) {
                    JSONObject paraModule = ((JSONObject) platformType).getJSONObject("paraModule");
                    if (paraModule == null) {
                        continue;
                    }
                    String pModule = paraModule.getString("module");
                    if (StringUtils.equals(pModule, module)) {
                        jsonObject = ((JSONObject) platformType);
                        break;
                    }
                }
            }

            JSONObject paraModuleJSON = jsonObject.getJSONObject("paraModule");
            if (Objects.isNull(paraModuleJSON)) {
                log.error("添加模型，无法从模型json文件中获取到模型信息，module:{}, classification:{}", module, engineClassification);
                throw new ServiceException("功能暂未实现");
            }

            // 添加ParaModule记录
            ParaModule paraModule = ModelLibraryServiceImpl.getParaModule(libraryId, jsonObject);
            paraModule.setUniqueId(UUID.randomUUID().toString(true));
            // 设置引擎使用的显示分类
            paraModule.setClassification(showClassification);
            // 是否集成模型
            paraModule.setIsIntegration(isIntegration ? CommonConstants.TRUE : CommonConstants.FALSE);

            if (StringUtils.isBlank(paraModule.getType())) {
                log.error("添加模型，无法从模型json文件中获取到模型类型，module:{}, classification:{}， json:{}", module, engineClassification, json);
                throw new ServiceException("功能暂未实现");
            }

            paraModule.setLibraryUniqueId(libraryUniqueId);
            paraModule.setAuthor(userName);
            paraModule.setState(addForm.getState());

            // 针对模型的重名规则，在同一模型库下不允许重名
            if (checkDuplicate(module, paraModule.getType(), libraryId, null)) {
                if (isPlat) {
                    throw new ServiceException("平台名称重复，请修改平台名称");
                } else {
                    throw new ServiceException("组件名称重复，请修改组件名称");
                }
            }

            String relativePath = "";
            // 集成模型统一放在 GlobalConst.INTEGRATION_DIR_PATH 目录下
            if (isPlat) {
                relativePath += "platforms/" + fileName;
            } else {
                // 组件模型
                // 集成组件模型放在 GlobalConst.INTEGRATION_DIR_PATH/other/
                // 普通组件模型放在 other/
                if (isIntegration) {
                    relativePath += GlobalConst.INTEGRATION_DIR_PATH + "/";
                }
                relativePath += "other/" + fileName;
            }

            save(paraModule);

            // 写入 excel
            writeExcelParaModule(localPath,paraModule);

            moduleId = paraModule.getId();

            paraModuleJSON.put("sourceFile", relativePath);
            // json里分类存引擎实际用的分类
            paraModuleJSON.put("classification", engineClassification);
            // 添加ParaModuleJson记录
            ParaModuleJson paraModuleJson = new ParaModuleJson();
            paraModuleJson.setDetail(jsonObject.toJSONString());
            paraModuleJson.setModuleId(paraModule.getId());
            paraModuleJson.setModelUniqueId(paraModule.getUniqueId());
            paraModuleJson.setLibraryUniqueId(libraryUniqueId);
            paraModuleJsonService.save(paraModuleJson);

            // 同步模型库本地文件夹至远程文件服务
            String rootPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);
            // 拷贝临时平台文件至模型库
            if (StringUtils.isBlank(addForm.getModuleFilePath())) {
                FileUtil.copy(new File(moduleFilePath), Paths.get(rootPath, relativePath).toFile(), true);
                if (isPlat) {
                    // 平台模型在setup.txt增加include_once
                    ModelLibraryUtil.addPlatToSetUpFile(rootPath, relativePath);
                }
            }
        } catch (ServiceException se) {
            throw se;
        } catch (Exception e) {
            log.error("添加模型信息异常", e);
            throw new ServiceException("添加模型信息异常");
        } finally {
            try {
                FileUtil.del(output);
            } catch (Exception e) {
                log.error("删除临时文件夹失败", e);
            }
        }
        return moduleId;
    }

    private void writeExcelParaModule(String localPath, ParaModule paraModule) throws Exception {
        String excelPath = Paths.get(localPath, GlobalConst.DESCRIPTION_FILE_PATH).toAbsolutePath().toString();
        File excelFile = FileUtil.file(excelPath);
        if (!FileUtil.exist(excelFile)) {
            FileUtil.mkdir(excelFile.getParentFile());
            ClassPathResource template = new ClassPathResource("templates/model_description_template.xlsx");
            try (InputStream inputStream = template.getInputStream()) {
                FileUtil.writeFromStream(inputStream, excelFile);
            }
        }

        String classification = paraModule.getClassification();

        // 移除前缀
        classification = classification.replace("装备模型.平台模型","");
        classification = classification.replace("装备模型.平台部件模型","");
        classification = classification.substring(1);

        String[] split = classification.split("\\.");

        List<String> rowData = getRowData(paraModule, split);

        ExcelUtil.appendDataToExcel(excelPath,rowData);
    }

    private static List<String> getRowData(ParaModule paraModule, String[] split) {
        List<String> rowData = new ArrayList<>();

        if (split.length == 3) {
            rowData.add(split[0]);
            rowData.add(split[1]);
            rowData.add(split[2]);
        } else if(split.length == 2) {
            rowData.add(split[0]);
            rowData.add(split[1]);
            rowData.add("");
        } else {
            rowData.add("");
            rowData.add("");
            rowData.add("");
        }

        String described = paraModule.getDescribed();
        rowData.add(described);
        rowData.add("");

        rowData.add(paraModule.getState());
        rowData.add(paraModule.getModule());
        rowData.add(paraModule.getResources2d());
        return rowData;
    }

    /**
     * 更新模型的基本信息
     * 1、EP_PARA_MODULE
     * 2、MODEL_META_INFO
     *
     * @param paraModuleEditForm
     * @param userId
     */
    @Override
    public Long saveModelBaseInfo(ParaModuleInfoEditForm paraModuleEditForm, Long userId) {

        ParaModuleForm paraModuleForm = paraModuleEditForm.getParaModuleForm();
        Long targetModelId = paraModuleForm.getId();

        //1.校验参数
        ParaModule paraModuleOld = this.getById(paraModuleForm.getId());
        if (Objects.isNull(paraModuleOld)) {
            throw new BaseException(SystemErrorType.ARGUMENT_NOT_VALID, "模型id传参错误");
        }
        Long libraryId = paraModuleOld.getLibraryId();
        paraModuleForm.setLibraryId(libraryId);

        //2.统一处理模型时间
        ParaModule paraModule = paraModuleConvert.toParaModule(paraModuleForm);
        paraModule.setUpdatedTime(LocalDateTime.now().toString());

        //3.保存模型
        String image = paraModuleEditForm.getParaModuleForm().getImage();
        if (StringUtils.isNotBlank(image)) {
            Long imageResourceId = Long.parseLong(image);
            Resource imageResource = resourceService.getById(imageResourceId);
            if (Objects.nonNull(imageResource)) {
                paraModule.setResources2d(imageResource.getName());
            }
        }
        String threeResourcesId = paraModuleForm.getResources3d();
        if (StringUtils.isNotBlank(threeResourcesId)) {
            Long threeResourceId = Long.parseLong(threeResourcesId);
            Resource threeResource = resourceService.getById(threeResourceId);
            if (Objects.nonNull(threeResource)) {
                paraModule.setResources3d(threeResource.getName());
                paraModuleForm.setResources3d(paraModule.getResources3d());
            }
        }

        // 平台模型的分类修改会影响到实际的引擎分类
        this.updateById(paraModule);

        return targetModelId;
    }

    /**
     * 删除一个模型
     *
     * @param id     模型ID
     * @param userId
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean delete(Long id, Long userId) {
        ParaModule paraModule = this.getById(id);
        if (Objects.isNull(paraModule)) return true;
        Long libraryId = paraModule.getLibraryId();
        if (Objects.isNull(libraryId)) return true;

        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        deleteModels(paraModule.getLibraryId(), Collections.singletonList(paraModule));
        return true;
    }

    /**
     * 复制一个模型
     *
     * @param id     模型ID
     * @param userId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long copy(Long id, Long userId, String newName) throws IOException {
        ParaModule paraModule = getById(id);
        if (Objects.isNull(paraModule) || paraModule.getIsDeleted().equals(ParaModuleIsDeletedEnum.YES.getCode())) {
            throw new ServiceException("未找到对应模型");
        }

        ParaModuleJson paraModuleJson = paraModuleJsonService.getByModuleId(id);
        if (paraModuleJson == null) {
            throw new ServiceException("未找到对应模型");
        }

        String detail = paraModuleJson.getDetail();
        if (detail == null) {
            throw new ServiceException("未找到对应模型");
        }

        String oldName = paraModule.getModule();

        String newModuleName = newName;
        if (StringUtils.isBlank(newName)) {
            newModuleName = oldName + "_1";
        }

        String moduleParentType;
        String moduleSourceFile;
        ObjectMapper mapper = JsonObjectUtil.getObjectMapper();
        try {
            JsonNode detailJson = mapper.readValue(detail, JsonNode.class);
            JsonNode module = detailJson.get("paraModule");
            if (module == null) {
                throw new ServiceException("未找到模型配置");
            }
            moduleParentType = module.get("parentType").asText();
            moduleSourceFile = module.get("sourceFile").asText();
        } catch (JsonProcessingException e) {
            log.error("模型配置解析失败", e);
            throw new ServiceException("模型配置解析失败");
        }

        String oldSourceFileBasePath = FilenameUtils.getPath(moduleSourceFile);
        String oldSourceFileName = FilenameUtils.getBaseName(moduleSourceFile);
        String newFileName = oldSourceFileName + "_1" + ".txt";

        Long libraryId = paraModule.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);
        String modelLibraryDir = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        String setupFilePath = Paths.get(modelLibraryDir, "setup.txt").toAbsolutePath().toString();
        PlatformComponentOperUtil.copyModel(modelLibraryDir, setupFilePath, paraModule.getModule(),
                newModuleName, newFileName, moduleParentType, moduleSourceFile);

        String newSetupFileName = IdUtil.simpleUUID() + ".txt";
        File tmpSetupFile = Paths.get(modelLibraryDir, newSetupFileName).normalize().toAbsolutePath().toFile();
        try {
            FileUtils.writeStringToFile(tmpSetupFile, "include_once " + oldSourceFileBasePath + newFileName, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("文件写入错误", e);
            throw new ServiceException("文件写入错误");
        }

        ParaModuleAddForm form = new ParaModuleAddForm();
        form.setLibraryId(libraryId);
        form.setModule(newModuleName);
        form.setModuleFilePath(tmpSetupFile.getAbsolutePath());
        String classification = paraModule.getClassification();
        form.setShowClassification(classification);
        if (StringUtils.contains(classification, ModelCategoryEnum.MODEL.getMsg())) {
            form.setType(GlobalConst.MODEL_TYPE_PLATFORM);
        } else {
            form.setType(GlobalConst.MODEL_TYPE_COMPONENT);
        }
        Long newModuleId;
        try {
            newModuleId = addPara(form, userId);
        } finally {
            FileUtils.deleteQuietly(tmpSetupFile);
        }

        ParaModule newModule = new ParaModule();
        newModule.setId(newModuleId);
        newModule.setSide(paraModule.getSide());
        newModule.setIcon(paraModule.getIcon());
        newModule.setState(paraModule.getState());
        newModule.setDescribed(paraModule.getDescribed());
        newModule.setResources2d(paraModule.getResources2d());
        newModule.setResources3d(paraModule.getResources3d());
        newModule.setSymbol(paraModule.getSymbol());
        newModule.setSimilarityComp(paraModule.getSimilarityComp());
        newModule.setSimilarityPerform(paraModule.getSimilarityPerform());
        newModule.setSimilarityProc(paraModule.getSimilarityProc());
        newModule.setSimilarityWar(paraModule.getSimilarityWar());
        newModule.setSimilarityTotal(paraModule.getSimilarityTotal());
        baseMapper.updateById(newModule);

        return newModuleId;
    }

    /**
     * 获取挂载了指定组件的平台列表（平铺）
     *
     * @param modelId
     * @return
     */
    @Override
    public List<UsedPlatformVo> getUsedPlatforms(Long modelId) {
        ParaModule componentModel = getById(modelId);
        if (Objects.isNull(componentModel) || componentModel.getIsDeleted().equals(ParaModuleIsDeletedEnum.YES.getCode())) {
            throw new ServiceException("未找到对应模型");
        }

        return findUsedPlatforms(componentModel.getModule(), componentModel.getType(), componentModel.getLibraryId(), false);
    }

    /**
     * 获取挂载了指定组件的平台列表（平铺）
     * 包含数据库和平台缓存
     *
     * @param componentName 组件名称
     * @param componentType 组件类型 [commType, moverType, sensorType, processorType,......]
     * @param libraryId     模型库ID
     * @return
     */
    @Override
    public List<UsedPlatformVo> findUsedPlatforms(String componentName, String componentType, Long libraryId, boolean isNative) {
        List<Long> jsonIds = paraModuleJsonMapper.selectAllByLibraryId(libraryId);
        if (CollectionUtil.isEmpty(jsonIds)) {
            return Collections.emptyList();
        }

        return findPlatforms(componentName, componentType, libraryId, isNative, jsonIds);
    }

    @Override
    public List<ParaModule> findPlatformsWithSameSourceFile(String sourceFile, Long libraryId) {
        List<Long> jsonIds = paraModuleJsonMapper.selectAllModelsByLibraryId(libraryId);
        if (CollectionUtil.isEmpty(jsonIds)) {
            return Collections.emptyList();
        }

        // 拆解任务
        List<List<Long>> splitList = ListUtil.split(jsonIds, 100);
        CountDownLatch countDownLatch = new CountDownLatch(splitList.size());
        // 同步列表
        List<ParaModule> result = Collections.synchronizedList(new ArrayList<>());
        for (List<Long> split : splitList) {
            taskExecutor.submit(() -> {
                try {
                    for (Long jsonId : split) {
                        ParaModuleJson json = paraModuleJsonMapper.selectById(jsonId);
                        String detail = json.getDetail();
                        JSONObject jsonObject = JSON.parseObject(detail);
                        String tmpSourceFile = jsonObject.getJSONObject("paraModule").getString("sourceFile");
                        if (tmpSourceFile.equals(sourceFile)) {
                            result.add(JsonObjectUtil.readValue(jsonObject.getJSONObject("paraModule").toJSONString(), ParaModule.class));
                        }
                    }
                } catch (Exception e) {
                    log.error("解析出错", e);
                }
                countDownLatch.countDown();
            });
        }
        try {
            countDownLatch.await();
        } catch (Exception e) {
            log.error("执行平台组件解析中断", e);
            throw new ServiceException("执行平台组件解析中断");
        }
        return result;
    }

    private List<UsedPlatformVo> findPlatforms(String componentName, String componentType, Long libraryId, boolean isNative, List<Long> jsonIds) {
        // 拆解任务
        List<List<Long>> splitList = ListUtil.split(jsonIds, 100);
        CountDownLatch countDownLatch = new CountDownLatch(splitList.size());
        // 同步列表
        List<UsedPlatformVo> result = Collections.synchronizedList(new ArrayList<>());
        for (List<Long> split : splitList) {
            taskExecutor.submit(() -> {
                try {
                    for (Long jsonId : split) {
                        ParaModuleJson json = paraModuleJsonMapper.selectById(jsonId);
                        Long platId = json.getModuleId();
                        String detail = json.getDetail();
                        JSONObject jsonObject = JSON.parseObject(detail);
                        String platName = jsonObject.getJSONObject("paraModule").getString("module");
                        String platSourceFile = jsonObject.getJSONObject("paraModule").getString("sourceFile");
                        JSONObject componentMapJsonObject = jsonObject.getJSONObject("component");
                        // 根据类型获取指定的组件列表
                        String componentTypeName = ComponentTypeUtil.getComponentTypeName(componentType);
                        // 找寻指定的组件进行操作
                        findUsedPlatformInComponentType(componentMapJsonObject.getJSONArray(componentTypeName), componentName, isNative,
                                componentJsonObject -> {
                                    UsedPlatformVo usedPlatformVo = new UsedPlatformVo();
                                    usedPlatformVo.setPlatId(platId);
                                    usedPlatformVo.setPlatName(platName);
                                    usedPlatformVo.setPlatSourceFile(platSourceFile);
                                    usedPlatformVo.setComponentType(componentName);
                                    usedPlatformVo.setComponentName(componentJsonObject.getJSONObject("paraModule").getString("module"));
                                    usedPlatformVo.setType(componentJsonObject.getJSONObject("paraModule").getString("type"));
                                    result.add(usedPlatformVo);
                                });
                    }
                } catch (Exception e) {
                    log.error("解析出错", e);
                }
                countDownLatch.countDown();
            });
        }
        try {
            countDownLatch.await();
        } catch (Exception e) {
            log.error("执行平台组件解析中断", e);
            throw new ServiceException("执行平台组件解析中断");
        }
        return result;
    }

    /**
     * 获取平台的具体一个组件分类(comm, weapon, sensor, processor, ...)里的使用了指定类型的组件
     *
     * @param specificComponentArray 具体分类的组件列表
     * @param componentName          组件的名称
     * @return
     */
    private void findUsedPlatformInComponentType(JSONArray specificComponentArray,
                                                 String componentName,
                                                 boolean isNative,
                                                 Consumer<JSONObject> consumer) {
        if (Objects.isNull(specificComponentArray)) {
            return;
        }
        for (int i = 0; i < specificComponentArray.size(); i++) {
            JSONObject com = specificComponentArray.getJSONObject(i);
            String type = com.getJSONObject("paraModule").getString("parentType");
            Boolean nativeComponent = com.getBoolean("nativeComponent");
            if (Objects.isNull(nativeComponent)) {
                nativeComponent = false;
            }
            if (componentName.equals(type) && Objects.equals(isNative, nativeComponent)) {
                consumer.accept(com);
            }
        }
    }


    /**
     * 移除模型在模型库本地缓存中的内容
     *
     * @param libraryId
     * @param models
     */
    @Override
    public void deleteModels(Long libraryId, List<ParaModule> models) {
        if (CollectionUtil.isEmpty(models)) {
            return;
        }

        List<Long> modelIds = models.stream().map(ParaModule::getId).collect(Collectors.toList());

        // 待删除的模型记录
        List<ParaModuleJson> jsonList = paraModuleJsonService.list(new LambdaQueryWrapper<ParaModuleJson>()
                .eq(ParaModuleJson::getIsDeleted, CommonConstants.FALSE)
                .in(ParaModuleJson::getModuleId, modelIds)
        );
        if (CollectionUtil.isEmpty(jsonList)) {
            // 清除模型
            ParaModule moduleUpdate = new ParaModule();
            moduleUpdate.setIsDeleted(ParaModuleIsDeletedEnum.YES.getCode());
            update(moduleUpdate, new LambdaQueryWrapper<ParaModule>().in(ParaModule::getId, modelIds));
            return;
        }
        String modelLibraryDir = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        String setupFilePath = Paths.get(modelLibraryDir, "setup.txt").toAbsolutePath().toString();
        Map<Long, ParaModuleJson> map = jsonList.stream().collect(Collectors.toMap(ParaModuleJson::getModuleId, a -> a, (a1, a2) -> a2));

        List<String> sourceFiles = new ArrayList<>();
        for (ParaModule tmp : models) {
            Long modelId = tmp.getId();
            boolean isPlat = ModelLibraryUtil.isPlat(tmp.getType());
            ParaModuleJson paraModuleJson = map.get(modelId);
            if (Objects.nonNull(paraModuleJson)) {
                JSONObject jsonObject = JSON.parseObject(paraModuleJson.getDetail());
                JSONObject paraModule = jsonObject.getJSONObject("paraModule");
                String filePath = paraModule.getString("sourceFile");
                // 获取filePath文件中包含的模型
                List<ParaModule> fileList = findPlatformsWithSameSourceFile(filePath, libraryId);
                File file = Paths.get(modelLibraryDir, filePath).toFile();
                boolean isOnlyOne = fileList.size() <= 1;
                if (isPlat) {
                    if (isOnlyOne) {
                        FileUtil.del(file);
                    } else {
                        try {
                            PlatformComponentOperUtil.delModelType(modelLibraryDir, setupFilePath, tmp.getModule());
                        } catch (Exception e) {
                            log.info("删除模型脚本失败", e);
                        }
                    }
                    sourceFiles.add(filePath);
                } else {
                    // 组件除了删除本身的文件外还需要删除引用
                    List<UsedPlatformVo> usedPlatforms = getUsedPlatforms(modelId);
                    if (CollectionUtil.isNotEmpty(usedPlatforms)) {
                        for (UsedPlatformVo a : usedPlatforms) {
                            deleteComponentInPlatform(libraryId, tmp, paraModuleJson, a);
                        }
                    }
                    if (isOnlyOne) {
                        FileUtil.del(file);
                    } else {
                        PlatformComponentOperUtil.delModelType(modelLibraryDir, setupFilePath, tmp.getModule());
                    }
                }
            }
        }
        ModelLibraryUtil.removePlatFromSetUpFile(modelLibraryDir, sourceFiles);

        // 清除模型、模型json、行为树关联
        ParaModule moduleUpdate = new ParaModule();
        moduleUpdate.setIsDeleted(ParaModuleIsDeletedEnum.YES.getCode());
        update(moduleUpdate, new LambdaQueryWrapper<ParaModule>().in(ParaModule::getId, modelIds));

        ParaModuleJson moduleJson = new ParaModuleJson();
        moduleJson.setIsDeleted(CommonConstants.TRUE);
        paraModuleJsonService.update(moduleJson, new LambdaQueryWrapper<ParaModuleJson>()
                .in(ParaModuleJson::getModuleId, modelIds)
                .eq(ParaModuleJson::getIsDeleted, CommonConstants.FALSE));

        BehaviorProcessorMap behaviorProcessorMapUpdate = new BehaviorProcessorMap();
        behaviorProcessorMapUpdate.setIsDeleted(CommonConstants.TRUE);
        behaviorProcessorMapService.update(behaviorProcessorMapUpdate, new LambdaQueryWrapper<BehaviorProcessorMap>()
                .in(BehaviorProcessorMap::getProcessorId, modelIds)
                .eq(BehaviorProcessorMap::getIsDeleted, CommonConstants.FALSE));
    }

    private void deleteComponentInPlatform(Long libraryId, ParaModule componentModule, ParaModuleJson componentJson, UsedPlatformVo a) {

        String modelLibraryDir = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        boolean isIntegration = CommonConstants.TRUE.equals(componentModule.getIsIntegration());
        Long platId = a.getPlatId();
        String tgtPlatType = a.getPlatName();
        String tgtComponentCustomName = a.getComponentName();
        String componentType = componentModule.getType();
        String platSourceFile = a.getPlatSourceFile();

        ParaModuleJson platformJson = paraModuleJsonService.getByModuleId(platId);
        PlatformInfo platformInfo = JsonObjectUtil.readValue(platformJson.getDetail(), PlatformInfo.class);
        // 获取当前的平台文件中存在的组件实例及所属文件
        Map<String, String> componentParentFileInPlatform = ModelLibraryUtil.getComponentParentFileInPlatform(platformInfo);
        String componentParentFileJsonStr = JsonObjectUtil.toJsonString(componentParentFileInPlatform);

        ModelLibraryUtil.delComponentToPlatform(platformInfo, componentType, tgtComponentCustomName);

        ParaModuleJson update = new ParaModuleJson();
        update.setId(platformJson.getId());
        update.setModuleId(platId);
        update.setDetail(JsonObjectUtil.toJsonString(platformInfo));
        paraModuleJsonService.updateById(update);

        String tgtPlatPath = Paths.get(modelLibraryDir, platSourceFile).toAbsolutePath().toString();
        // 调用exe执行文件级别的删除组件
        if (isIntegration) {
            // 集成的组件模型
            PlatformComponentOperUtil.delIntegrationComponent(modelLibraryDir, componentParentFileJsonStr, tgtPlatType, tgtPlatPath, tgtComponentCustomName);
        } else {
            PlatformComponentOperUtil.delComponent(modelLibraryDir, componentParentFileJsonStr, tgtPlatType, tgtPlatPath, tgtComponentCustomName);
        }
    }


    /**
     * 移除原生集成模型在平台上的挂载
     *
     * @param libraryId             模型库ID
     * @param integrationCategories 集成模型分类
     */
    @Override
    public void deleteIntegrationNativeInModelLibraryLocalDir(Long libraryId, List<ModelCategoryForm> integrationCategories) {
        if (CollectionUtil.isEmpty(integrationCategories)) {
            return;
        }

        List<Long> categoryIds = integrationCategories.stream().map(ModelCategoryForm::getCategoryId).collect(Collectors.toList());

        for (ModelCategoryForm categoryForm : integrationCategories) {
            String json = categoryForm.getJson();
            String type;
            if (StringUtils.isBlank(json)) {
                type = ComponentTypeUtil.guessIntegrationComponentType(categoryForm.getEnginePath());
            } else {
                JSONObject jsonObject = JSON.parseObject(json);
                type = jsonObject.getJSONObject("paraModule").getString("type");
            }
            // 获取挂载了集成模型分类的平台
            List<UsedPlatformVo> usedPlatforms = findUsedPlatforms(categoryForm.getType(), type, libraryId, true);
            if (CollectionUtil.isEmpty(usedPlatforms)) {
                continue;
            }
            for (UsedPlatformVo usedPlatform : usedPlatforms) {
                deleteIntegrationNativeComponentInPlatform(libraryId, type, usedPlatform, categoryForm);
            }
        }

        // 删除指定的集成模型分类
        ModelCategoryForm update = new ModelCategoryForm();
        update.setIsDeleted(ParaModuleIsDeletedEnum.YES.getCode());
        modelCategoryFormService.update(update, new LambdaQueryWrapper<ModelCategoryForm>().in(ModelCategoryForm::getCategoryId, categoryIds));

    }

    /**
     * 删除原生集成组件在平台中的挂载
     *
     * @param libraryId
     * @param componentType       weaponType commType processorType...
     * @param usedPlatform
     * @param integrationCategory
     */
    private void deleteIntegrationNativeComponentInPlatform(Long libraryId, String componentType, UsedPlatformVo usedPlatform, ModelCategoryForm integrationCategory) {
        String modelLibraryDir = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        Long platId = usedPlatform.getPlatId();
        String tgtPlatType = usedPlatform.getPlatName();
        String platSourceFile = usedPlatform.getPlatSourceFile();
        String tgtComponentCustomName = usedPlatform.getComponentName();

        // 删除platformInfo对象中的挂在组件信息
        ParaModuleJson platformJson = paraModuleJsonService.getByModuleId(platId);

        PlatformInfo platformInfo = JsonObjectUtil.readValue(platformJson.getDetail(), PlatformInfo.class);
        Map<String, String> componentParentFileInPlatform = ModelLibraryUtil.getComponentParentFileInPlatform(platformInfo);
        String parentFileJsonStr = JSON.toJSONString(componentParentFileInPlatform);

        // 删除平台中集成组件实例
        String tgtPlatPath = Paths.get(modelLibraryDir, platSourceFile).toAbsolutePath().toString();
        PlatformComponentOperUtil.delIntegrationComponent(modelLibraryDir, parentFileJsonStr, tgtPlatType, tgtPlatPath, tgtComponentCustomName);

        ModelLibraryUtil.delComponentToPlatform(platformInfo, componentType, tgtComponentCustomName);
        // 将处理后的platformInfo写回数据库
        ParaModuleJson update = new ParaModuleJson();
        update.setId(platformJson.getId());
        update.setModuleId(platId);
        update.setDetail(JsonObjectUtil.toJsonString(platformInfo));
        paraModuleJsonService.updateById(update);
    }

    /**
     * 默认在一个模型库下
     *
     * @param list
     * @return
     */
    @Override
    public List<ParaModuleVo> fillInfo(List<ParaModule> list) {
        if (CollectionUtil.isEmpty(list)) {
            return Collections.emptyList();
        }

        // 拼装信息
        List<ParaModuleVo> paraModuleVos = this.paraModuleConvert.sourceToTarget(list);

        // 获取额外的资源信息
        Map<Long, ModelMetaInfoVo> metaInfoMap = convertToVo(list);


        Long libraryId = list.get(0).getLibraryId();
        Set<String> showClassificationSet = new HashSet<>();
        for (ParaModuleVo vo : paraModuleVos) {
            showClassificationSet.add(vo.getClassification());
        }
        Map<String, String> showToEngineMap = modelCategoryFormService.showToEngineMap(showClassificationSet, libraryId);

        for (ParaModuleVo vo : paraModuleVos) {
            String classification = vo.getClassification();
            // 显示用的分类处理
            ModelLibraryUtil.dealClassification(vo, classification);
            ModelLibraryUtil.dealEngineClassification(vo, showToEngineMap.get(classification));

            // 处理资源信息
            vo.dealResourceInfo(metaInfoMap.get(vo.getId()));

            vo.dealSimilarity();

            String resourceExtra2d = vo.getResourceExtra2d();
            if (StringUtils.isNotBlank(resourceExtra2d)) {
                List<String> resourceExtraList = JSON.parseArray(resourceExtra2d, String.class);
                vo.setResourceExtra2dPath(resourceExtraList);
            }
        }
        return paraModuleVos;
    }

    private Map<Long, ModelMetaInfoVo> convertToVo(List<ParaModule> list) {
        HashSet<String> threeResourceNameSet = new HashSet<>();
        HashSet<String> imageResourceNameSet = new HashSet<>();
        for (ParaModule paraModule : list) {
            String imageResourceName = paraModule.getResources2d();
            if (org.apache.commons.lang3.StringUtils.isNotBlank(imageResourceName)) {
                imageResourceNameSet.add(imageResourceName);
            }
            String threeResource = paraModule.getResources3d();
            if (org.apache.commons.lang3.StringUtils.isNotBlank(threeResource)) {
                threeResourceNameSet.add(threeResource);
            }
        }
        Map<String, Resource> threeResourceInfoMap = new HashMap<>();
        Map<String, Resource> imageResourceInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(threeResourceNameSet)) {
            threeResourceInfoMap.putAll(resourceService.list(
                            new LambdaQueryWrapper<Resource>()
                                    .eq(Resource::getType, ResourceTypeEnum.THREE_DIMENSION_MODEL.getCode())
                                    .eq(Resource::getIsDelete, CommonConstants.FALSE)
                                    .in(Resource::getName, threeResourceNameSet))
                    .parallelStream().collect(Collectors.toMap(Resource::getName, a -> a, (a1, a2) -> a2)));
        }
        if (CollectionUtil.isNotEmpty(imageResourceNameSet)) {
            imageResourceInfoMap.putAll(resourceService.list(
                            new LambdaQueryWrapper<Resource>()
                                    .eq(Resource::getType, ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode())
                                    .eq(Resource::getIsDelete, CommonConstants.FALSE)
                                    .in(Resource::getName, imageResourceNameSet))
                    .parallelStream().collect(Collectors.toMap(Resource::getName, a -> a, (a1, a2) -> a2)));
        }
        Set<Long> fileIds = new HashSet<>();
        if (CollectionUtil.isNotEmpty(threeResourceInfoMap)) {
            fileIds.addAll(threeResourceInfoMap.values().stream().map(Resource::getFileId).filter(Objects::nonNull).collect(Collectors.toSet()));
        }
        if (CollectionUtil.isNotEmpty(imageResourceInfoMap)) {
            fileIds.addAll(imageResourceInfoMap.values().stream().map(Resource::getFileId).filter(Objects::nonNull).collect(Collectors.toSet()));
        }
        Map<String, JsonNode> fileInfoMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(fileIds)) {
            // 分批
            List<List<Long>> partition = Lists.partition(new ArrayList<>(fileIds), 300);
            for (List<Long> splitFileIds : partition) {
                // 获取三维模型的名称
                MinioFileInfoGetRequest fileInfoGetRequest = new MinioFileInfoGetRequest();
                fileInfoGetRequest.setIds(splitFileIds);

                JsonNode resultJsonNode = ResultHandleUtil.handle(() -> minioFeignClient.infos(fileInfoGetRequest), "获取文件信息失败");
                ArrayNode array = (ArrayNode) resultJsonNode;
                if (!array.isEmpty()) {
                    for (JsonNode fileCommonNode : array) {
                        long fileId = fileCommonNode.get("id").asLong();
                        fileInfoMap.put(fileId + "", fileCommonNode);
                    }
                }
            }
        }

        Map<Long, ModelMetaInfoVo> map = new HashMap<>();
        for (ParaModule module : list) {
            ModelMetaInfoVo modelMetaInfoVo = new ModelMetaInfoVo();
            map.put(module.getId(), modelMetaInfoVo);

            String imageResourceName = module.getResources2d();
            if (StringUtils.isNotBlank(imageResourceName)) {
                Resource imageResource = imageResourceInfoMap.get(imageResourceName);
                if (Objects.nonNull(imageResource)) {
                    modelMetaInfoVo.setImageResourceId(imageResource.getId());
                    Long fileId = imageResource.getFileId();
                    modelMetaInfoVo.setImageResourceFileId(fileId);
                    if (Objects.nonNull(fileId)) {
                        JsonNode node = fileInfoMap.get(fileId.toString());
                        if (Objects.nonNull(node) && !node.isNull()) {
                            String fileUrl = node.get("fileUrl").asText();
                            modelMetaInfoVo.setImageResourceUrl(fileUrl);
                            String originalName = node.get("originalName").asText();
                            modelMetaInfoVo.setImageResourceFileName(originalName);
                        }
                    }
                }
            }
            String threeResourceName = module.getResources3d();
            if (StringUtils.isNotBlank(threeResourceName)) {
                modelMetaInfoVo.setThreeResource(threeResourceName);
                Resource threeDimensionResource = threeResourceInfoMap.get(threeResourceName);
                if (Objects.nonNull(threeDimensionResource)) {
                    modelMetaInfoVo.setThreeResourceId(threeDimensionResource.getId());
                    fillThreeDimensionBaseInfo(modelMetaInfoVo, threeDimensionResource);
                    Long threeDimensionFileId = threeDimensionResource.getFileId();
                    modelMetaInfoVo.setThreeResourceFileId(threeDimensionFileId);
                    if (Objects.nonNull(threeDimensionFileId)) {
                        JsonNode node = fileInfoMap.get(threeDimensionFileId.toString());
                        if (Objects.nonNull(node) && !node.isNull()) {
                            String fileUrl = node.get("fileUrl").asText();
                            modelMetaInfoVo.setThreeResourceUrl(fileUrl);
                            String originalName = node.get("originalName").asText();
                            modelMetaInfoVo.setThreeResourceFileName(originalName);
                        }
                    }
                }
            }
        }
        return map;
    }


    private void addRecentAccess(Long moduleId, Long userId) {
        RecentAccessAddReq req = new RecentAccessAddReq();
        req.setUserId(userId);
        req.setModuleId(moduleId);
        recentAccessModuleService.addAccess(req);
    }

    /**
     * 处理一些显示用数据
     * 1、非平台中的组件加上“是否集成模型“的标记
     * 2、将分类转换为显示用的分类
     *
     * @param vo
     * @param libraryId
     */
    @Override
    public void dealDisplay(ParaModuleJsonVo vo, Long libraryId) {
        String detail = vo.getDetail();
        JSONObject jsonObject = JSON.parseObject(detail);
        JSONObject componentJson = jsonObject.getJSONObject("component");
        if (Objects.nonNull(componentJson)) {
            // 处理成多个集合
            Set<String> keys = componentJson.getInnerMap().keySet();

            Set<String> engineClassificationSet = new HashSet<>();
            for (String key : keys) {
                JSONArray componentArray = componentJson.getJSONArray(key);
                if (Objects.isNull(componentArray)) {
                    return;
                }
                for (int i = 0; i < componentArray.size(); i++) {
                    JSONObject componentArrayJSONObject = componentArray.getJSONObject(i);
                    String engineClassification = componentArrayJSONObject.getJSONObject("paraModule").getString("classification");
                    engineClassificationSet.add(engineClassification);
                }
            }
            // 找出所属该模型库下的分类
            Map<String, ModelCategoryForm> engineToShowClassification = modelCategoryFormService.engineToShowMapNew2(engineClassificationSet, libraryId);

            for (String key : keys) {
                dealDisplayInPlatComponent(componentJson.getJSONArray(key), engineToShowClassification);
            }
        }
        vo.setDetail(jsonObject.toJSONString());
    }

    /**
     * “是否集成模型”的标记
     * “是否原生类的实例”的标记
     * 转换分类至显示用分类
     *
     * @param componentArray
     */
    private void dealDisplayInPlatComponent(JSONArray componentArray, Map<String, ModelCategoryForm> engineToShowClassificationMap) {
        if (Objects.isNull(componentArray)) {
            return;
        }
        for (int i = 0; i < componentArray.size(); i++) {
            JSONObject jsonObject = componentArray.getJSONObject(i);
            String engineClassification = jsonObject.getJSONObject("paraModule").getString("classification");

            jsonObject.getJSONObject("paraModule").put("engineClassification", engineClassification);
            ModelCategoryForm modelCategoryForm = engineToShowClassificationMap.get(engineClassification);

            String showPath = Objects.isNull(modelCategoryForm) ? null : modelCategoryForm.getShowPath();
            if (StringUtils.isNotBlank(showPath)) {
                jsonObject.getJSONObject("paraModule").put("classification", showPath);
            } else {
                // 未找到时直接默认为引擎用分类
                jsonObject.getJSONObject("paraModule").put("classification", engineClassification);
            }

            // 默认值处理
            Boolean isNative = jsonObject.getBoolean("nativeComponent");
            if (Objects.isNull(isNative)) {
                jsonObject.put("nativeComponent", false);
            }
            Boolean isIntegration = jsonObject.getBoolean("integration");
            if (Objects.isNull(isIntegration)) {
                jsonObject.put("integration", false);
            }

            // 增加一个标签
            String label = Objects.isNull(modelCategoryForm) ? null : modelCategoryForm.getLabel();
            jsonObject.put("label", label);
        }
    }

    @Override
    public void exportModels(HttpServletResponse response, ExportModelReq req) {
        Long libraryId = req.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        ModelLibrary library = modelLibraryService.getById(libraryId);
        if (Objects.isNull(library) || CommonConstants.TRUE.equals(library.getIsDelete())) {
            throw new ServiceException("模型库不存在");
        }
        List<Long> modelIds = req.getModelIds();
        String setUpFile = genSetUpFile(modelIds);
        if (Objects.isNull(setUpFile)) {
            throw new ServiceException("模型为空");
        }
        String cacheDir = new File(setUpFile).getParentFile().getAbsolutePath();
        String moduleLibraryLocalPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        String mainName = FileUtil.mainName(moduleLibraryLocalPath);

        try {
            // 调用DLL生成依赖文件
            // 依赖的文件路径
            List<String> path = new ArrayList<>();
            // 依赖的文件输入流
            List<InputStream> inputStreams = new ArrayList<>();

            List<String> dependencyFileList = getDependencyFileList(setUpFile, moduleLibraryLocalPath, cacheDir);
            for (String fileRelativePath : dependencyFileList) {
                inputStreams.add(FileUtil.getInputStream(Paths.get(moduleLibraryLocalPath, fileRelativePath)));
                path.add(mainName + "/" + fileRelativePath);
            }

            path.add(mainName + "/" + "setup.txt");
            inputStreams.add(FileUtil.getInputStream(setUpFile));
            log.debug("模型导出, 依赖列表:{}", JSON.toJSONString(path));

            // 导出依赖的元数据表格信息,平台的描述信息
            List<String> filePathList = modelLibraryService.dealPlatformCategoryInfoAndDescriptionInModelLibraryDirWhenExport(moduleLibraryLocalPath, library.getId(), modelIds);
            for (String p : filePathList) {
                String relativePath = Paths.get(moduleLibraryLocalPath).relativize(Paths.get(p)).toString();
                path.add(mainName + "/" + relativePath);
                inputStreams.add(FileUtil.getInputStream(p));
            }

            try {
                ServletOutputStream os = response.getOutputStream();
                String exportName = library.getName() + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
                CommonUtil.setHeaderFileName(response, exportName + ".zip");
                if (req.isEncrypt()) {
                    ByteArrayOutputStream bOs = new ByteArrayOutputStream();
                    ZipUtil.zip(bOs, path.toArray(new String[]{}), inputStreams.toArray(new InputStream[]{}));
                    libraryEncryptor.encryptLibrary(bOs.toByteArray(), os);
                    os.flush();
                } else {
                    ZipUtil.zip(os, path.toArray(new String[]{}), inputStreams.toArray(new InputStream[]{}));
                }
            } catch (Exception e) {
                log.error("输入流写入异常", e);
                throw new ServiceException("输出流写入异常");
            }
        } finally {
            try {
                // 清掉临时目录
                FileUtil.del(cacheDir);
            } catch (Exception ignore) {

            }
        }
    }

    @Override
    public void exportPlatformType(HttpServletResponse response, Long id) {
        ParaModule paraModule = this.getById(id);
        if (Objects.isNull(paraModule) || ParaModuleIsDeletedEnum.YES.getCode().equals(paraModule.getIsDeleted())) {
            throw new ServiceException("未找到模型");
        }

        if (!paraModule.getType().equals("platform")) {
            throw new ServiceException("仅支持平台模型");
        }

        ModelLibrary library = modelLibraryService.getOne(
                Wrappers.<ModelLibrary>lambdaQuery()
                        .eq(ModelLibrary::getUniqueId, paraModule.getLibraryUniqueId())
                        .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
        );
        if (Objects.isNull(library)) {
            throw new ServiceException("模型库不存在");
        }

        ModelJniInvokeManager.setCurrentUsedModelLibraryId(library.getId());

        List<Long> modelIds = Collections.singletonList(id);
        String setUpFile = genSetUpFile(modelIds);
        if (Objects.isNull(setUpFile)) {
            throw new ServiceException("模型为空");
        }
        String cacheDir = new File(setUpFile).getParentFile().getAbsolutePath();
        String moduleLibraryLocalPath = modelLibraryService.getModuleLibraryLocalPath(library.getId());
        String mainName = FileUtil.mainName(moduleLibraryLocalPath);

        try {
            List<String> path = new ArrayList<>();
            List<InputStream> inputStreams = new ArrayList<>();

            writePlatDoc(path, inputStreams, mainName, paraModule);
            writePlatImage(path, inputStreams, mainName, paraModule.getResources2d());

            List<String> dependencyFileList = getDependencyFileList(setUpFile, moduleLibraryLocalPath, cacheDir);
            for (String fileRelativePath : dependencyFileList) {
                inputStreams.add(FileUtil.getInputStream(Paths.get(moduleLibraryLocalPath, fileRelativePath)));
                path.add(mainName + "/" + fileRelativePath);
            }

            path.add(mainName + "/" + "setup.txt");
            inputStreams.add(FileUtil.getInputStream(setUpFile));
            log.debug("模型导出, 依赖列表:{}", JSON.toJSONString(path));

            try {
                ServletOutputStream os = response.getOutputStream();
                CommonUtil.setHeaderFileName(response, paraModule.getModule() + ".zip");
                ZipUtil.zip(os, path.toArray(new String[]{}), inputStreams.toArray(new InputStream[]{}));
            } catch (Exception e) {
                log.error("输入流写入异常", e);
                throw new ServiceException("输出流写入异常");
            }
        } finally {
            try {
                FileUtils.deleteQuietly(new File(cacheDir));
            } catch (Exception ignore) {
            }
        }
    }

    private void writePlatImage(
            List<String> path,
            List<InputStream> inputStreams,
            String mainName,
            String resourceName
    ) {
        try {
            getResourceStream(resourceName, (name, stream) -> {
                path.add(mainName + "/doc/images/" + name);
                inputStreams.add(stream);
            });
        } catch (Exception e) {
            log.info("写入文件失败", e);
        }
    }

    private void getResourceStream(String name, BiConsumer<String, InputStream> consumer) {
        LambdaQueryWrapper<Resource> query = Wrappers.<Resource>lambdaQuery()
                .eq(Resource::getType, ResourceTypeEnum.TWO_DIMENSION_IMAGE.getCode())
                .eq(Resource::getIsDelete, CommonConstants.FALSE)
                .eq(Resource::getName, name)
                .last("limit 1");

        Resource resource = resourceService.getOne(query);
        if (Objects.isNull(resource)) {
            throw new ServiceException("资源不存在");
        }

        MinioFileCommonVo file = ResultHandleUtil.handle(() -> minioFeignClient.get(resource.getFileId()), "获取文件信息失败");
        if (file == null) {
            throw new ServiceException("获取文件异常");
        }

        consumer.accept(file.getOriginalName(), minioFeignClient.downloadFile(resource.getFileId()));
    }

    private void writePlatDoc(List<String> path,
                              List<InputStream> inputStreams,
                              String mainName,
                              ParaModule paraModule) {
        ClassPathResource resource = new ClassPathResource("templates/platform_type_template.rst");
        try {
            InputStream tplStream = resource.getInputStream();
            String template = IOUtils.toString(tplStream, StandardCharsets.UTF_8);

            String classification = paraModule.getClassification();
            String[] classifications = org.apache.commons.lang3.StringUtils.split(classification, ".");

            String pc = "";
            String sc = "";
            String tc = "";
            if (classifications.length > 2) {
                pc = classifications[2];
            }
            if (classifications.length > 3) {
                sc = classifications[3];
            }
            if (classifications.length > 4) {
                tc = classifications[4];
            }

            template = template.replace("${PC}", ensureNotNull(pc));
            template = template.replace("${SC}", ensureNotNull(sc));
            template = template.replace("${TC}", ensureNotNull(tc));
            template = template.replace("${DESCRIPTION}", ensureNotNull(paraModule.getDescribed()));
            template = template.replace("${CREDIBILITY}", ensureNotNull(paraModule.getSimilarityTotal()));
            template = template.replace("${COUNTRY}", ensureNotNull(paraModule.getState()));
            template = template.replace("${NAME}", ensureNotNull(paraModule.getModule()));
            template = template.replace("${IMAGE_DIR}", "images");
            template = template.replace("${SYMBOL}", ensureNotNull(paraModule.getSymbol()));
            template = template.replace("${3D_MODEL}", ensureNotNull(paraModule.getResources3d()));

            InputStream stream = IOUtils.toInputStream(template, StandardCharsets.UTF_8);

            path.add(mainName + "/doc/" + paraModule.getModule() + ".rst");
            inputStreams.add(stream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String ensureNotNull(String str) {
        return str == null ? "" : str;
    }

    @Override
    public ModelParseAggVo parseModels(List<MultipartFile> files) {
        ModelParseAggVo modelParseAggVo = new ModelParseAggVo();
        String modelParseCacheDir = LocalCacheUtil.genModelCommonCacheRandomPath(MODEL_PARSE_PREFIX);
        String randomId = Paths.get(modelParseCacheDir).toFile().getName();
        modelParseAggVo.setRandomId(randomId);
        List<Future<Boolean>> futures = new ArrayList<>();
        for (MultipartFile file : files) {
            String originalFilename = file.getOriginalFilename();
            if (StringUtils.isBlank(originalFilename)) {
                continue;
            }
            String[] paths = originalFilename.split("/");
            if (paths.length < 2) {
                continue;
            }
            String path = Paths.get(modelParseCacheDir, originalFilename.substring(originalFilename.indexOf("/") + 1)).toAbsolutePath().toString();
            Future<Boolean> future = MODEL_PARSE_EXECUTOR_SERVICE.submit(() -> {
                try {
                    // 将file存入path中
                    byte[] fileData = IOUtils.toByteArray(file.getInputStream());
                    FileUtil.writeBytes(libraryEncryptor.decryptFile(fileData), new File(path));
                    return true;
                } catch (IOException e) {
                    log.error("文件写入本地缓存异常", e);
                    return false;
                }
            });
            futures.add(future);
        }
        try {
            for (Future<Boolean> future : futures) {
                try {
                    if (!future.get()) {
                        throw new ServiceException("本地写入本地缓存异常");
                    }
                } catch (ExecutionException | InterruptedException e) {
                    throw new ServiceException("本地写入本地缓存异常");
                }
            }
            // 获取setup.txt文件
            String setupFile = Paths.get(modelParseCacheDir, ModelLibraryUtil.SET_UP_FILE_NAME).toAbsolutePath().toString();
            if (!FileUtil.exist(setupFile)) {
                throw new ServiceException("setup文件未上传");
            }

            // 调用dll进行模型库解析
            String outputFile = Paths.get(modelParseCacheDir, cn.hutool.core.lang.UUID.fastUUID().toString(true)).toAbsolutePath().toString();
            ModelImportUtil.parseModelList(setupFile, outputFile);

            // 解析outputFile
            String data = FileUtil.readUtf8String(outputFile);
            List<ModelParseInfoVo> modelParseInfoVos = JSON.parseArray(data, ModelParseInfoVo.class);

            List<String> platformModelNames = modelParseInfoVos.stream().map(ModelParseInfoVo::getName).collect(Collectors.toList());
            Map<String, ModelMetaInfoVo> spatialDomainMap = new HashMap<>();
            if (CollectionUtil.isNotEmpty(platformModelNames)) {
                spatialDomainMap.putAll(modelMetaInfoService.infoMap(platformModelNames));
            }

            // 填充平台类型的值
            modelParseInfoVos = modelParseInfoVos.stream()
                    // 过滤掉武器平台的模型
//                    .filter(a -> !Objects.equals(a.getCategory(), 1))
                    .peek(info -> {
                        String filePath = info.getFilePath();
                        info.setFilePath(filePath.substring(modelParseCacheDir.length() + 1));

                        // 显示页面使用的分类名
                        ModelMetaInfoVo modelMetaInfoVo = spatialDomainMap.get(info.getName());
                        if (Objects.nonNull(modelMetaInfoVo)) {
                            info.setSpatialDomain(modelMetaInfoVo.getModelClassification());
                        }
                    })
                    .collect(Collectors.toList());
            modelParseAggVo.setInfos(modelParseInfoVos);
            MODEL_PARSE_CACHE.put(randomId, null);
            // 增加定时
            return modelParseAggVo;
        } catch (ServiceException se) {
            // 异常, 清理资源
            try {
                FileUtil.del(modelParseCacheDir);
            } catch (Exception ignore) {

            }
            throw se;
        }
    }

    /**
     * 模型导入
     *
     * @param aggVo
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importModels(ModelImportAggVo aggVo) {
        String randomId = aggVo.getRandomId();
        Long libraryId = aggVo.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        ModelLibrary library = modelLibraryService.getById(libraryId);

        Map<Long, String> userInfoMap = ResultHandleUtil.handle(() -> userFeign.userNameMap(Collections.singletonList(LoginUtil.currentUserId())), "获取用户信息失败");
        String userName = userInfoMap.get(LoginUtil.currentUserId());

        String modelCommonCacheRandomPath = LocalCacheUtil.genModelCommonCacheRandomPath(MODEL_PARSE_PREFIX, randomId);
        if (!FileUtil.exist(modelCommonCacheRandomPath)) {
            throw new ServiceException("当前模型导入缓存已失效, 请重新选择模型库并导入");
        }
        // 导入模型使用的临时缓存目录
        String importModelsCache = LocalCacheUtil.genModelCommonCacheRandomPath(MODEL_PARSE_PREFIX);

        try {
            // 再次续期
            MODEL_PARSE_CACHE.put(randomId, null);

            List<ModelImportAggVo.ModelImportInfoVo> importModels = aggVo.getImportModels();
            Map<String, ModelImportAggVo.ModelImportInfoVo> sourceFileMap = importModels.stream()
                    .peek(a -> a.setSourceFile(a.getSourceFile().replace("\\", "/")))
                    .collect(Collectors.toMap(ModelImportAggVo.ModelImportInfoVo::getSourceFile, a -> a, (a1, a2) -> a2));
            Set<String> sourceFiles = sourceFileMap.keySet();

            // 获取导入模型需要依赖的文件列表
            String setupFile = Paths.get(importModelsCache, "setup.txt").toAbsolutePath().toString();
            FileUtil.appendLines(sourceFiles.stream().map(sourceFile -> "include_once " + sourceFile).collect(Collectors.toList()), setupFile, StandardCharsets.UTF_8);
            List<String> paths = getDependencyFileList(setupFile, modelCommonCacheRandomPath, importModelsCache);

            String moduleLibraryLocalPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);

            // 需要写入的文件列表
            ConcurrentHashSet<String> writeFileSet = new ConcurrentHashSet<>();
            // 需要写入的平台模型文件列表
            ConcurrentHashSet<String> writeModelFileSet = new ConcurrentHashSet<>();
            // 检查文件是否会有冲突
            conflictFileCheck(aggVo.getLibraryId(), modelCommonCacheRandomPath, moduleLibraryLocalPath, sourceFiles, paths, writeFileSet, writeModelFileSet);

            String libraryUniqueId = library.getUniqueId();

            // 数据库写入
            if (CollectionUtil.isNotEmpty(writeFileSet)) {
                String jsonFilePath = null;
                String backSetupFile = Paths.get(importModelsCache, "setup.back").toAbsolutePath().toString();
                String targetSetupFilePath = Paths.get(modelCommonCacheRandomPath, "setup.txt").toAbsolutePath().toString();
                // 将原setup.txt进行备份
                FileUtil.copy(targetSetupFilePath, backSetupFile, true);
                try {
                    // 将需要导入的模型生成的setup.txt替换，用该setup.txt生成需要导入的模型
                    FileUtil.copy(setupFile, targetSetupFilePath, true);

                    // 平台的描述信息
                    List<LibraryModelInfoImport> descriptionList = modelLibraryService.dealPlatformCategoryInfoAndDescriptionInModelLibraryDirWhenImport(modelCommonCacheRandomPath, libraryId, libraryUniqueId, null);
                    Map<String, LibraryModelInfoImport> descriptionMap = descriptionList.stream()
                            .collect(Collectors.toMap(LibraryModelInfoImport::getModule, a -> a, (a1, a2) -> a2));

                    // 调用模型导入EXE进行解析
                    jsonFilePath = ModelLibraryImportUtil.getModelLibraryJsonFile(modelCommonCacheRandomPath);
                    ModelLibraryAnalyseUtil.getModels(jsonFilePath, consumerComponentInfoWhenImport(writeFileSet, libraryId, libraryUniqueId, descriptionMap, userName, moduleLibraryLocalPath, null),
                            behaviorNode -> {
                            });
                } catch (Exception e) {
                    try {
                        FileUtil.copy(backSetupFile, targetSetupFilePath, true);
                    } catch (Exception ignore) {
                    }
                    throw e;
                } finally {
                    try {
                        FileUtil.del(jsonFilePath);
                    } catch (Exception ignore) {
                    }
                }
                // 写setup.txt文件
                for (String sourceFile : writeModelFileSet) {
                    ModelLibraryUtil.addPlatToSetUpFile(moduleLibraryLocalPath, sourceFile);
                }
            }

            if (CollectionUtil.isNotEmpty(writeFileSet)) {
                // 进行合并
                log.debug("模型导入，文件写入模型库");
                for (String sourceFile : writeFileSet) {
                    FileUtil.copy(Paths.get(modelCommonCacheRandomPath, sourceFile).toFile(), Paths.get(moduleLibraryLocalPath, sourceFile).toFile(), true);
                }
            }

            // 清除模型导入缓存目录
            MODEL_PARSE_CACHE.remove(randomId);
        } catch (Exception e) {
            // 异常时重新续有效期
            MODEL_PARSE_CACHE.put(randomId, null);
            if (e instanceof ServiceException) {
                throw (ServiceException) e;
            } else {
                log.error("导入模型异常", e);
                throw new ServiceException("导入模型异常");
            }
        } finally {
            try {
                FileUtil.del(importModelsCache);
            } catch (Exception ignore) {

            }
        }
    }

    @Override
    public ModelArchiveImportResponse importModelArchive(Long libraryId, Path path) {
        ModelArchiveImportResponse response = new ModelArchiveImportResponse();

        ModelLibrary library = modelLibraryService.getById(libraryId);
        String libraryUniqueId = library.getUniqueId();

        Map<Long, String> userInfoMap = ResultHandleUtil.handle(() -> userFeign.userNameMap(Collections.singletonList(LoginUtil.currentUserId())), "获取用户信息失败");
        String userName = userInfoMap.get(LoginUtil.currentUserId());

        File modelImportTempDir = new File(LocalCacheUtil.genModelCommonCacheRandomPath("ModelImport"));
        modelImportTempDir.deleteOnExit();
        try {
            XZipUtil.unzip(path.toFile(), modelImportTempDir);

            Collection<File> files = FileUtils.listFiles(modelImportTempDir, null, true);
            File setupFile = null;
            for (File file : files) {
                if (file.getName().endsWith("setup.txt")) {
                    setupFile = file;
                    break;
                }
            }
            if (setupFile == null) {
                throw new ServiceException("setup.txt文件不存在");
            }

            String modelBaseDir = setupFile.getParent();
            Path modelBaseDirPath = Paths.get(modelBaseDir);
            Set<String> sourceFiles = new LinkedHashSet<>();
            for (File file : files) {
                Path relativePath = modelBaseDirPath.relativize(file.toPath());
                String sourceFilePath = org.apache.commons.lang3.StringUtils.replaceChars(
                        relativePath.toString(), '\\', '/'
                );
                sourceFiles.add(sourceFilePath);
            }

            String libraryLocalPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);

            ConcurrentHashSet<String> writeFileSet = new ConcurrentHashSet<>();
            ConcurrentHashSet<String> writeModelFileSet = new ConcurrentHashSet<>();
            ConcurrentHashSet<String> conflictFilePaths =
                    conflictFileCheck(libraryId, modelBaseDir, libraryLocalPath, sourceFiles, new ArrayList<>(sourceFiles), writeFileSet, writeModelFileSet);
            response.setConflictPaths(conflictFilePaths);

            if (CollectionUtil.isEmpty(writeFileSet)) {
                return response;
            }

            String jsonFilePath = null;
            StringBuilder warnMsg = new StringBuilder();
            Long[] newPlatIdList = new Long[1];
            try {
                List<LibraryModelInfoImport> descriptionList = modelLibraryService.dealPlatformCategoryInfoAndDescriptionInModelLibraryDirWhenImport(modelBaseDir, libraryId, libraryUniqueId, warnMsg);
                Map<String, LibraryModelInfoImport> descriptionMap = descriptionList.stream()
                        .collect(Collectors.toMap(LibraryModelInfoImport::getModule, a -> a, (a1, a2) -> a2));

                response.setMessage(warnMsg.toString());

                jsonFilePath = ModelLibraryImportUtil.getModelLibraryJsonFile(modelBaseDir);
                ModelLibraryAnalyseUtil.getModels(jsonFilePath, consumerComponentInfoWhenImport(writeFileSet, libraryId, libraryUniqueId, descriptionMap, userName, libraryLocalPath, newPlatIdList),
                        behaviorNode -> {
                        });

                response.setId(newPlatIdList[0]);
            } catch (Exception e) {
                log.error("导入模型失败", e);
                if (e instanceof ServiceException) {
                    throw (ServiceException) e;
                }
                throw new ServiceException("导入模型失败");
            } finally {
                if (jsonFilePath != null) {
                    FileUtils.deleteQuietly(new File(jsonFilePath));
                }
            }

            for (String sourceFile : writeModelFileSet) {
                if (!sourceFile.endsWith(".txt") || sourceFile.equals("setup.txt")) {
                    continue;
                }
                ModelLibraryUtil.addPlatToSetUpFile(libraryLocalPath, sourceFile);
            }

            for (String sourceFile : writeFileSet) {
                if (!sourceFile.endsWith(".txt") || sourceFile.equals("setup.txt")) {
                    continue;
                }
                FileUtil.copy(Paths.get(modelBaseDir, sourceFile).toFile(), Paths.get(libraryLocalPath, sourceFile).toFile(), true);
            }
        } finally {
            FileUtils.deleteQuietly(modelImportTempDir);
        }

        return response;
    }

    /**
     * 根据setup.txt解析出依赖的文件列表
     *
     * @param setupFile
     * @param modelCommonCacheRandomPath
     * @param importModelsCache
     * @return
     */
    private static List<String> getDependencyFileList(String setupFile, String modelCommonCacheRandomPath, String importModelsCache) {
        List<String> paths = new ArrayList<>();
        String outputFile = Paths.get(importModelsCache, "output.txt").toAbsolutePath().toString();
        try {
            ModelImportUtil.parseDependencies(modelCommonCacheRandomPath, setupFile, outputFile);
            FileUtil.readLines(new File(outputFile), StandardCharsets.UTF_8, (LineHandler) line -> {
                String tmp = modelCommonCacheRandomPath.replace("\\", "/");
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

    /**
     * 冲突文件检测
     *
     * @param libraryId
     * @param modelCommonCacheRandomPath 待导入模型文件缓存目录
     * @param moduleLibraryLocalPath     模型库目录
     * @param sourceFiles                需要导入的模型名称
     * @param paths                      需要导入的文件列表
     * @param writeFileSet
     * @param writeModelFileSet
     */
    private static ConcurrentHashSet<String> conflictFileCheck(Long libraryId,
                                                               String modelCommonCacheRandomPath, String moduleLibraryLocalPath,
                                                               Set<String> sourceFiles, List<String> paths,
                                                               ConcurrentHashSet<String> writeFileSet, ConcurrentHashSet<String> writeModelFileSet) {
        log.debug("模型导入, 文件冲突检查, libraryId:{}, libraryPath:{}, 待导入模型缓存目录:{}, 待导入模型列表:{}",
                libraryId, moduleLibraryLocalPath, modelCommonCacheRandomPath, JSON.toJSONString(sourceFiles));
        List<Future<?>> futures = new ArrayList<>();
        ConcurrentHashSet<String> conflictSet = new ConcurrentHashSet<>();
        // 需要新写入的文件
        for (String relativePath : paths) {
            futures.add(MODEL_PARSE_EXECUTOR_SERVICE.submit(() -> {
                try {
                    String targetFilePath = Paths.get(moduleLibraryLocalPath, relativePath).toAbsolutePath().toString();
                    if (FileUtil.exist(targetFilePath)) {
                        String originFilePath = Paths.get(modelCommonCacheRandomPath, relativePath).toAbsolutePath().toString();
                        if (!com.vire.code.scenario.scenario.utils.FileUtil.contentEquals(new File(originFilePath), new File(targetFilePath))) {
                            // version: v0
                            // 文件内容冲突, 提示就行, 不记录
                            log.warn("存在冲突文件[{}]", relativePath);

                            // version: v1
                            conflictSet.add(relativePath);
                        }
                    } else {
                        if (sourceFiles.contains(relativePath)) {
                            // 需要进行写入
                            writeModelFileSet.add(relativePath);
                        }
                    }
                    writeFileSet.add(relativePath);
                } catch (Exception e) {
                    log.error("对比文件是否相同异常", e);
                }
            }));
        }
        // 等待结束
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (InterruptedException | ExecutionException e) {
                throw new ServiceException("模型导入，多线程对比文件异常");
            }
        }
        return conflictSet;
    }

    @Override
    public Consumer<ComponentInfo> consumerComponentInfoWhenUpload(Set<String> keys, Long libraryId, String libraryUniqueId, String libraryDir,
                                                                   Map<String, LibraryModelInfoImport> descriptionMap, String authorName) {
        return model -> {
            ParaModuleInfo modelParaModuleInfo = model.getParaModule();
            String module = modelParaModuleInfo.getModule();
            String key = modelParaModuleInfo.getSourceFile();

            if (Objects.nonNull(keys) && !keys.contains(key)) {
                // 跳过
                return;
            }

            ParaModule paraModule = BeanUtil.copyProperties(modelParaModuleInfo, ParaModule.class);
            // 阵营、三维模型从脚本中读取
            String side = modelParaModuleInfo.getSide();
            if (StringUtils.isNotBlank(side)) {
                paraModule.setSide(SideTypeEnum.getMsgByCode(side));
            } else {
                paraModule.setSide("");
            }
            paraModule.setResources3d(modelParaModuleInfo.getIcon());

            paraModule.setLibraryId(libraryId);
            paraModule.setLibraryUniqueId(libraryUniqueId);
            String uuid = cn.hutool.core.lang.UUID.fastUUID().toString(true);
            paraModule.setUniqueId(uuid);

            if (org.apache.commons.lang3.StringUtils.isEmpty(paraModule.getState())) {
                paraModule.setState(StateEnum.UNKNOWN.getMsg());
            }

            paraModule.setUuid(uuid);
            paraModule.setSourceVersionUuid(uuid);
            // 默认版本
            paraModule.setVersion("1.0.0");
            paraModule.setIsDeleted(ParaModuleIsDeletedEnum.NO.getCode());

            if (model instanceof PlatformInfo) {
                // 从descriptionMap中查询
                LibraryModelInfoImport libraryModelInfoImport = descriptionMap.remove(module);
                if (Objects.isNull(libraryModelInfoImport)) {
                    // 如果是空，则warning
                    log.warn("模型【{}】未在模型配置表中配置, 采用默认处理方式", module);
                    libraryModelInfoImport = defaultCategoryStrategy(paraModule.getClassification(), libraryId, libraryUniqueId);
                } else {
                    // showPath
                    String showClassification = libraryModelInfoImport.getClassification();
                    String tmp = modelCategoryFormService.showToEngineMap(Collections.singleton(showClassification), libraryId).get(showClassification);
                    if (StringUtils.isBlank(tmp)) {
                        log.error("模型【{}】的分类【{}】不属于现有模型体系分类", module, showClassification);
                        throw new ServiceException(String.format("模型【%s】的分类【%s】不属于现有模型体系分类", module, showClassification));
                    }
                }
                paraModule.read(libraryModelInfoImport);
            } else {
                String classification = modelParaModuleInfo.getClassification();
                if (StringUtils.isNotBlank(classification)) {
                    String showClassification = modelCategoryFormService.engineToShowMap(Collections.singleton(classification), libraryId).get(classification);
                    showClassification = StringUtils.isBlank(showClassification) ? "" : showClassification;
                    paraModule.setClassification(showClassification);
                }
            }
            paraModule.setAuthor(authorName);
            // 保存ParaModule
            save(paraModule);
            // 模型ID
            Long moduleId = paraModule.getId();

            if (model instanceof PlatformInfo) {
                // 进行paraModuleJson处理
                Map<String, List<ComponentInfo>> components = ((PlatformInfo) model).getComponent();
                if (CollectionUtil.isNotEmpty(components)) {
                    for (Map.Entry<String, List<ComponentInfo>> entry : components.entrySet()) {
                        List<ComponentInfo> value = entry.getValue();
                        if (CollectionUtil.isNotEmpty(value)) {
                            for (ComponentInfo info : value) {
                                String componentName = info.getParaModule().getParentType();
                                ComponentInfo componentInfoTmp = nativeCacheService.getBaseComponentInfo(componentName);
                                info.setNativeComponent(Objects.nonNull(componentInfoTmp));
                                // 默认导入的都是非集成模型实例
                                info.setIntegration(false);
                            }
                        }
                    }
                }
            }

            // 保存ParaModuleJson
            ParaModuleJson moduleJson = new ParaModuleJson();
            moduleJson.setModuleId(moduleId);
            moduleJson.setModelUniqueId(paraModule.getUniqueId());
            moduleJson.setLibraryUniqueId(paraModule.getLibraryUniqueId());
            try {
                String s = new ObjectMapper().writeValueAsString(model);
                moduleJson.setDetail(s);
            } catch (JsonProcessingException e) {
                throw new ServiceException("模型信息序列化异常");
            }
            paraModuleJsonService.save(moduleJson);

            // 保存行为树映射
            JsonNode behaviorTree = model.getBehaviorTree();
            if (Objects.nonNull(behaviorTree)) {
                behaviorProcessorMapService.save(getBehaviorProcessorMap(paraModule));
            }
        };
    }

    /**
     * 当描述文件中未提供指定模型的描述时，采用默认的策略
     *
     * @param enginePath 平台模型的引擎分类只有三层 xxx.xxx.xxx
     * @return
     */
    public LibraryModelInfoImport defaultCategoryStrategy(String enginePath, Long libraryId, String libraryUniqueId) {
        LibraryModelInfoImport libraryModelInfoImport = new LibraryModelInfoImport();
        // 1.检查模型库中是否有该体系分类
        ModelCategoryForm path = modelCategoryFormService.findCategory(libraryId, null, enginePath, 2L);
        if (Objects.isNull(path)) {
            // 如果库中也不存在， 则需要自动建立一个分类用于存放该模型
            // 获取 实体模型.平台模型的记录，衍生一层其他
            ModelCategoryForm modelCategoryForm = genOtherCategory(libraryId, libraryUniqueId);
            libraryModelInfoImport.setClassification(modelCategoryForm.getShowPath());
        } else {
            libraryModelInfoImport.setClassification(path.getShowPath());
        }

        return libraryModelInfoImport;
    }

    private ModelCategoryForm genOtherCategory(Long libraryId, String libraryUniqueId) {
        ModelCategoryForm category = modelCategoryFormService.findCategory(libraryId, null, GlobalConst.DEFAULT_PLATFORM_ENGINE, 1L);
        if (Objects.isNull(category)) {
            throw new ServiceException("未找到平台模型分类");
        } else {
            ModelCategoryForm otherCategory = modelCategoryFormService.findCategory(libraryId, null, GlobalConst.DEFAULT_OTHER_PLATFORM_ENGINE, 2L);
            if (Objects.isNull(otherCategory)) {
                ModelCategoryForm modelCategoryForm = new ModelCategoryForm();
                modelCategoryForm.setCategoryName(GlobalConst.DEFAULT_OTHER_PLATFORM_CATEGORY);
                modelCategoryForm.setShowPath(category.getShowPath() + "." + DEFAULT_OTHER_PLATFORM_CATEGORY);
                modelCategoryForm.setEnginePath(GlobalConst.DEFAULT_OTHER_PLATFORM_ENGINE);
                modelCategoryForm.setCurrentCategory(2L);
                modelCategoryForm.setCurrentLevel(2L);
                modelCategoryForm.setLibraryId(libraryId);
                modelCategoryForm.setLibraryUniqueId(libraryUniqueId);
                modelCategoryForm.setParentId(category.getCategoryId());
                modelCategoryForm.setDescrip("");
                modelCategoryFormService.save(modelCategoryForm);
                return modelCategoryForm;
            } else {
                return otherCategory;
            }
        }
    }

    /**
     * 模型导入时，调用的消息逻辑
     *
     * @param keys
     * @param libraryId
     * @param libraryUniqueId
     * @param descriptionMap
     * @return
     */
    private Consumer<ComponentInfo> consumerComponentInfoWhenImport(Set<String> keys, Long libraryId, String libraryUniqueId,
                                                                    Map<String, LibraryModelInfoImport> descriptionMap, String authorName, String moduleLibraryLocalPath, Long[] newPlatIdList) {
        return model -> {
            ParaModuleInfo modelParaModuleInfo = model.getParaModule();
            String module = modelParaModuleInfo.getModule();
            String key = modelParaModuleInfo.getSourceFile();

            if (Objects.nonNull(keys) && !keys.contains(key)) {
                // 跳过
                return;
            }

            // 模型导入时，如果模型重复则更新
            ParaModule oldModule = getModuleByName(module, modelParaModuleInfo.getType(), libraryId);
            ParaModuleJson oldModuleJson = null;
            if (Objects.nonNull(oldModule)) {
                // 如果该模型已存在，比较待导入的模型与库中存在的模型是否文件名一致, 不一致则报错sourceFile，不相同则存在问题
                oldModuleJson = paraModuleJsonService.getByModuleId(oldModule.getId());
                ComponentInfo componentInfo = JsonObjectUtil.readValue(oldModuleJson.getDetail(), ComponentInfo.class);
                String existSourceFile = componentInfo.getParaModule().getSourceFile();
                String importSourceFile = modelParaModuleInfo.getSourceFile();
                if (!importSourceFile.equals(existSourceFile)) {
                    throw new ServiceException(String.format("导入的模型[%s]所在文件位置[%s]与已有模型所在文件位置[%s]不一致", module, importSourceFile, existSourceFile));
                }
            }

            ParaModule paraModule = BeanUtil.copyProperties(modelParaModuleInfo, ParaModule.class);
            String side = modelParaModuleInfo.getSide();
            if (StringUtils.isNotBlank(side)) {
                paraModule.setSide(SideTypeEnum.getMsgByCode(side));
            } else {
                paraModule.setSide("");
            }

            paraModule.setResources3d(modelParaModuleInfo.getIcon());

            paraModule.setLibraryId(libraryId);
            paraModule.setLibraryUniqueId(libraryUniqueId);
            String uuid = cn.hutool.core.lang.UUID.fastUUID().toString(true);
            paraModule.setUniqueId(uuid);

            if (org.apache.commons.lang3.StringUtils.isEmpty(paraModule.getState())) {
                paraModule.setState(StateEnum.UNKNOWN.getMsg());
            }

            paraModule.setUuid(uuid);
            paraModule.setSourceVersionUuid(uuid);
            // 默认版本
            paraModule.setVersion("1.0.0");
            paraModule.setIsDeleted(ParaModuleIsDeletedEnum.NO.getCode());

            if (model instanceof PlatformInfo) {
                // 从descriptionMap中查询
                LibraryModelInfoImport libraryModelInfoImport = descriptionMap.get(module);
                libraryModelInfoImport = resolveCategoryWhenImport(module, paraModule, libraryModelInfoImport, libraryId, libraryUniqueId);
                paraModule.read(libraryModelInfoImport);
            } else {
                String classification = modelParaModuleInfo.getClassification();
                if (StringUtils.isNotBlank(classification)) {
                    String showClassification = modelCategoryFormService.engineToShowMap(Collections.singleton(classification), libraryId).get(classification);
                    showClassification = StringUtils.isBlank(showClassification) ? "" : showClassification;
                    paraModule.setClassification(showClassification);
                }
            }
            paraModule.setAuthor(authorName);
            if (Objects.nonNull(oldModule)) {
                paraModule.setId(oldModule.getId());
                this.updateById(paraModule);

                ParaModule artifactModel = BeanUtil.copyProperties(oldModule, ParaModule.class);
                artifactModel.setIsDeleted(CommonConstants.TRUE);
                artifactModel.setId(null);
                save(artifactModel);
            } else {
                // 保存ParaModule
                save(paraModule);
            }
            // 模型ID
            Long moduleId = paraModule.getId();

            if (model instanceof PlatformInfo) {
                // 进行paraModuleJson处理
                Map<String, List<ComponentInfo>> components = ((PlatformInfo) model).getComponent();
                if (CollectionUtil.isNotEmpty(components)) {
                    for (Map.Entry<String, List<ComponentInfo>> entry : components.entrySet()) {
                        List<ComponentInfo> value = entry.getValue();
                        if (CollectionUtil.isNotEmpty(value)) {
                            for (ComponentInfo info : value) {
                                String componentName = info.getParaModule().getParentType();
                                ComponentInfo componentInfoTmp = nativeCacheService.getBaseComponentInfo(componentName);
                                info.setNativeComponent(Objects.nonNull(componentInfoTmp));
                                // 默认导入的都是非集成模型实例
                                info.setIntegration(false);
                            }
                        }
                    }
                }
                if (newPlatIdList != null) {
                    newPlatIdList[0] = moduleId;
                }
            }

            // 保存ParaModuleJson
            ParaModuleJson moduleJson = new ParaModuleJson();
            moduleJson.setModuleId(moduleId);
            moduleJson.setModelUniqueId(paraModule.getUniqueId());
            moduleJson.setLibraryUniqueId(paraModule.getLibraryUniqueId());
            try {
                String s = new ObjectMapper().writeValueAsString(model);
                moduleJson.setDetail(s);
            } catch (JsonProcessingException e) {
                throw new ServiceException("模型信息序列化异常");
            }

            if (Objects.nonNull(oldModule)) {
                ParaModuleJson update = new ParaModuleJson();
                update.setId(oldModuleJson.getId());
                update.setModuleId(moduleId);
                update.setDetail(moduleJson.getDetail());
                paraModuleJsonService.updateById(update);
            } else {
                paraModuleJsonService.save(moduleJson);
            }
        };
    }

    LibraryModelInfoImport resolveCategoryWhenImport(String module, ParaModule paraModule,
                                                     LibraryModelInfoImport libraryModelInfoImport,
                                                     Long libraryId, String libraryUniqueId) {
        if (Objects.isNull(libraryModelInfoImport)) {
            log.warn("模型【{}】未在模型配置表中配置, 采用默认分类处理", module);
            return defaultCategoryStrategy(paraModule.getClassification(), libraryId, libraryUniqueId);
        }

        // showClassification 描述文件中指定的分类
        String showClassification = libraryModelInfoImport.getClassification();
        String engineClassification = modelCategoryFormService
                .showToEngineMap(Collections.singleton(showClassification), libraryId)
                .get(showClassification);
        if (StringUtils.isBlank(engineClassification)) {
            log.warn("模型【{}】的分类【{}】不属于现有模型体系分类, 采用默认分类处理", module, showClassification);
            return defaultCategoryStrategy(paraModule.getClassification(), libraryId, libraryUniqueId);
        }
        return libraryModelInfoImport;
    }

    private static BehaviorProcessorMap getBehaviorProcessorMap(ParaModule paraModule) {
        BehaviorProcessorMap behaviorProcessorMap = new BehaviorProcessorMap();
        behaviorProcessorMap.setBehaviorName(paraModule.getModule());
        behaviorProcessorMap.setProcessorId(paraModule.getId());
        behaviorProcessorMap.setModelUniqueId(paraModule.getUniqueId());
        behaviorProcessorMap.setLibraryId(paraModule.getLibraryId());
        behaviorProcessorMap.setLibraryUniqueId(paraModule.getLibraryUniqueId());
        behaviorProcessorMap.setProcessorName(paraModule.getModule());
        return behaviorProcessorMap;
    }


    @Override
    public void dealModelFromModelLibrary(String jsonFilePath, Long libraryId, String libraryUniqueId, String libraryDir, List<LibraryModelInfoImport> descriptionList) {
        try {
            Map<Long, String> userInfoMap = ResultHandleUtil.handle(() -> userFeign.userNameMap(Collections.singletonList(LoginUtil.currentUserId())), "获取用户信息失败");
            String userName = userInfoMap.get(LoginUtil.currentUserId());

            Map<String, LibraryModelInfoImport> descriptionMap = descriptionList.stream().collect(Collectors.toMap(LibraryModelInfoImport::getModule, a -> a, (a1, a2) -> a2));
            Consumer<ComponentInfo> componentInfoConsumer = consumerComponentInfoWhenUpload(null, libraryId, libraryUniqueId, libraryDir, descriptionMap, userName);
            ModelLibraryAnalyseUtil.getModels(jsonFilePath, componentInfoConsumer, behaviorNode -> {
                String name = behaviorNode.get("name").asText();
                BehaviorNode node = new BehaviorNode();
                node.setName(name);
                node.setDetail(behaviorNode.toString());
                node.setLibraryId(libraryId);
                node.setLibraryUniqueId(libraryUniqueId);
                behaviorNodeService.save(node);
            });
        } catch (Exception e) {
            log.error("处理模型库异常", e);
            throw new ServiceException("处理模型库异常, " + e.getMessage());
        }
    }

    /**
     * 移除过期的模型导入缓存
     *
     * @param randomId
     */
    private static void removeParseModelCache(String randomId) {
        String modelCommonCacheRandomPath = LocalCacheUtil.genModelCommonCacheRandomPath(MODEL_PARSE_PREFIX, randomId);
        log.debug("移除模型导入的缓存, cachePath:{}", modelCommonCacheRandomPath);
        try {
            FileUtil.del(modelCommonCacheRandomPath);
        } catch (Exception e) {
            log.error("移除模型导入的缓存异常, cachePath:{}", modelCommonCacheRandomPath, e);
        }
    }

    private String genSetUpFile(List<Long> modelIds) {
        if (CollectionUtil.isEmpty(modelIds)) {
            return null;
        }

        List<ParaModuleJson> paraModuleJsons = paraModuleJsonService.listByModuleIds(modelIds);
        List<Object> sourceFileList = paraModuleJsons.stream().map(paraModuleJson -> {
            String detail = paraModuleJson.getDetail();
            JSONObject jsonObject = JSON.parseObject(detail);
            return jsonObject.getJSONObject("paraModule").get("sourceFile");
        }).distinct().collect(Collectors.toList());

        // 生成setup.txt
        String cacheDirStr = LocalCacheUtil.genModelCommonCacheRandomPath(MODEL_EXPORT_KEY);
        String setupFile = Paths.get(cacheDirStr, "setup.txt").toAbsolutePath().toString();

        try {
            FileUtil.appendLines(sourceFileList.stream().map(sourceFile -> "include_once " + sourceFile).collect(Collectors.toList()),
                    setupFile, StandardCharsets.UTF_8);

            sourceFileList.forEach(sourceFile -> {
            });
        } catch (IORuntimeException e) {
            try {
                FileUtil.del(cacheDirStr);
            } catch (Exception ignore) {

            }
            log.error("生成setup文件异常", e);
            throw new ServiceException("生成setup文件异常");
        }
        return setupFile;
    }

    @Override
    public String addLiteratureWithModel(ParaModule model, ModelLiteratureAddForm addForm) {
        return modelLiteratureMapService.addLiteraturesAndLinkModel(model, addForm);
    }

    /**
     * 平台模型关联文献列表
     *
     * @param addForm
     */
    @Override
    public void addModelLiteratureLink(ParaModule model, ModelLiteratureLinkAddForm addForm) {
        modelLiteratureMapService.addModelLiteratureMap(model, addForm);
    }

    /**
     * 获取模型相关的文献列表
     *
     * @param id
     * @return
     */
    @Override
    public List<ModelLiteratureMapVo> relatedLiteratures(Long id) {
        return modelLiteratureMapService.literaturesByModelId(id);
    }

    @Override
    public void removeModelLiteratureLink(ParaModule paraModule, ModelLiteratureRemoveLinkForm removeForm) {
        modelLiteratureMapService.removeModelLiteratureMap(paraModule, removeForm);
    }

    @Override
    public ModelFileTreeGetResponse getFileTree(Long libraryId) {
        String libraryLocalPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        File root = new File(libraryLocalPath);
        List<ModelFileTreeGetResponse.ModelFileTreeNode> tree = getFileTree(root, path -> {
            Path relativePath = root.toPath().relativize(Paths.get(path));
            return StringUtils.replace(relativePath.toString(), "\\", "/");
        });

        ModelFileTreeGetResponse response = new ModelFileTreeGetResponse();
        response.setTree(tree);

        return response;
    }

    private List<ModelFileTreeGetResponse.ModelFileTreeNode> getFileTree(File root, Function<String, String> pathRewriter) {
        File[] files = root.listFiles(f -> {
            if (f.isDirectory() && StringUtils.equalsAnyIgnoreCase(f.getName(), ".git")) {
                return false;
            }
            return !StringUtils.endsWithAny(f.getName(), ".log", ".xlsx", ".yaml");
        });

        if (files == null || files.length == 0) {
            return Collections.emptyList();
        }

        Arrays.sort(files, (f1, f2) -> {
            if (f1.isDirectory() && !f2.isDirectory()) return -1;
            if (!f1.isDirectory() && f2.isDirectory()) return 1;
            return f1.getName().compareToIgnoreCase(f2.getName());
        });

        List<ModelFileTreeGetResponse.ModelFileTreeNode> nodes = new ArrayList<>();
        for (File f : files) {
            List<ModelFileTreeGetResponse.ModelFileTreeNode> children = getFileTree(f, pathRewriter);
            ModelFileTreeGetResponse.ModelFileTreeNode node = new ModelFileTreeGetResponse.ModelFileTreeNode();
            node.setChildren(children);
            node.setName(f.getName());
            node.setPath(pathRewriter.apply(f.getPath()));
            node.setDirectory(f.isDirectory());
            nodes.add(node);
        }

        return nodes;
    }

    @Override
    public void modifyFileContent(ModelFileContentModifyRequest request) throws IOException {
        String libraryLocalPath = modelLibraryService.getModuleLibraryLocalPath(request.getLibraryId());

        Map<String, byte[]> files = new HashMap<>();
        files.put("setup.txt", ("include_once " + request.getSourceFile()).getBytes(StandardCharsets.UTF_8));
        files.put(request.getSourceFile(), request.getContent().getBytes(StandardCharsets.UTF_8));

        // TODO: 可以自定义导入逻辑，优化速度
        String platformDescriptionPath = Paths.get(libraryLocalPath, GlobalConst.DESCRIPTION_FILE_PATH).toAbsolutePath().toString();
        log.debug("platformDescriptionPath: {}", platformDescriptionPath);
        if (FileUtil.exist(platformDescriptionPath)) {
            files.put(GlobalConst.DESCRIPTION_FILE_PATH, FileUtils.readFileToByteArray(new File(platformDescriptionPath)));
        }


        Map<String, String> dependencies = request.getDependencies();
        if (dependencies != null && !dependencies.isEmpty()) {
            for (String path : dependencies.keySet()) {
                String content = dependencies.get(path);
                files.put(path, content.getBytes(StandardCharsets.UTF_8));
            }
        }

        List<MultipartFile> multipartFiles = new ArrayList<>();
        for (String path : files.keySet()) {
            byte[] content = files.get(path);
            path = Paths.get("Library", path).toString();
            path = StringUtils.replace(path, "\\", "/");
            FileItem fileItem = new DiskFileItem(
                    "file", "text/plain;charset=UTF-8", false,
                    path, content.length, null
            );
            IOUtils.copy(new ByteArrayInputStream(content), fileItem.getOutputStream());
            CommonsMultipartFile multipartFile = new CommonsMultipartFile(fileItem);
            multipartFile.setPreserveFilename(true);
            multipartFiles.add(multipartFile);
        }

        ModelParseAggVo modelParseAggVo = parseModels(multipartFiles);
        ModelImportAggVo modelImportAggVo = convertToImportVo(request, modelParseAggVo);
        importModels(modelImportAggVo);
    }

    private ModelImportAggVo convertToImportVo(ModelFileContentModifyRequest request, ModelParseAggVo modelParseAggVo) {
        List<ModelImportAggVo.ModelImportInfoVo> importModels = new ArrayList<>();
        for (ModelParseInfoVo info : modelParseAggVo.getInfos()) {
            ModelImportAggVo.ModelImportInfoVo modelImportInfoVo = new ModelImportAggVo.ModelImportInfoVo();
            modelImportInfoVo.setModelName(info.getName());
            modelImportInfoVo.setSourceFile(info.getFilePath());
            modelImportInfoVo.setCategory(info.getCategory());
            importModels.add(modelImportInfoVo);
        }

        ModelImportAggVo modelImportAggVo = new ModelImportAggVo();
        modelImportAggVo.setLibraryId(request.getLibraryId());
        modelImportAggVo.setRandomId(modelParseAggVo.getRandomId());
        modelImportAggVo.setImportModels(importModels);
        return modelImportAggVo;
    }


    @Override
    public String getFileContent(ModelFileContentGetRequest request) {
        Long libraryId = request.getLibraryId();

        String sourceFile = request.getSourceFile();
        String localPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        log.debug("localPath:{},sourceFile:{}", localPath, sourceFile);

        String fileContent = FileUtil.readUtf8String(Paths.get(localPath, sourceFile).toFile());
        log.debug("fileContent:{}", fileContent);

        return fileContent;
    }

    @Override
    public String getEntryFile(Long id) {
        ParaModuleJson moduleJson = paraModuleJsonService.getByModuleId(id);
        return getEntryFile(moduleJson.getDetail());
    }

    @Override
    public String getEntryFileByName(String libraryName, String name) {
        ModelLibrary library = modelLibraryService.getModuleLibraryByName(libraryName);
        if (library == null) {
            throw new ServiceException("模型库[" + libraryName + "]不存在");
        }

        LambdaQueryWrapper<ParaModule> moduleQuery = new LambdaQueryWrapper<ParaModule>()
                .eq(ParaModule::getLibraryId, library.getId())
                .eq(ParaModule::getModule, name)
                .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                .last("limit 1");
        ParaModule paraModule = baseMapper.selectOne(moduleQuery);
        if (paraModule == null) {
            throw new ServiceException("模型[" + name + "]不存在");
        }

        return getEntryFile(paraModule.getId());
    }

    private String getEntryFile(String jsonDetail) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readValue(jsonDetail, JsonNode.class);
            JsonNode paraModule = root.get("paraModule");
            if (paraModule != null) {
                JsonNode sourceFile = paraModule.get("sourceFile");
                if (sourceFile != null) {
                    return sourceFile.asText();
                }
            }
        } catch (JsonProcessingException e) {
            log.error("获取入口文件失败", e);
            throw new ServiceException("获取入口文件失败");
        }
        return null;
    }

    @Override
    public JsonNode getDefinitions(ModelFileDefinitionLocationGetRequest request) {
        Long libraryId = request.getLibraryId();

        String libraryLocalPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        String entryFile = Paths.get(libraryLocalPath, "setup.txt").toAbsolutePath().toString();

        ScenarioNativeUtil.getInstance().SetWorkPath(-99, "library", entryFile);
        String jsonStr = JacksonUtil.toJsonStr(request);
        String res = ScenarioNativeUtil.getInstance().GoToDefinitions(-99, jsonStr);

        return LibResultUtil.handleObject(res, JsonNode.class);
    }

    @Override
    public void setParamConfig(Long libraryId, ModelLibraryConfig.ParamConfig.Param param) {
        ModelLibraryConfig config = modelLibraryService.getConfig(libraryId);
        if (config == null) {
            config = new ModelLibraryConfig();
        }

        ModelLibraryConfig.ParamConfig paramConfig = config.getParamConfig();
        if (paramConfig == null) {
            paramConfig = new ModelLibraryConfig.ParamConfig();
        }

        Map<String, List<ModelLibraryConfig.ParamConfig.Param>> paramMap = paramConfig.getParamMap();
        if (paramMap == null) {
            paramMap = new HashMap<>();
        }

        List<ModelLibraryConfig.ParamConfig.Param> params = paramMap.computeIfAbsent(param.getType(), k -> new ArrayList<>());

        params.removeIf(p -> StringUtils.equals(p.getLevel(), param.getLevel()));
        params.add(param);

        paramConfig.setParamMap(paramMap);
        config.setParamConfig(paramConfig);

        modelLibraryService.setConfig(libraryId, config);
    }

    @Override
    public void setMultiConfig(Long libraryId, List<ModelLibraryConfig.ParamConfig.Param> params) {
        ModelLibraryConfig config = modelLibraryService.getConfig(libraryId);
        if (config == null) {
            config = new ModelLibraryConfig();
        }

        ModelLibraryConfig.ParamConfig paramConfig = config.getParamConfig();
        if (paramConfig == null) {
            paramConfig = new ModelLibraryConfig.ParamConfig();
        }

        Map<String, List<ModelLibraryConfig.ParamConfig.Param>> paramMap = paramConfig.getParamMap();
        if (paramMap == null) {
            paramMap = new HashMap<>();
        }

        for (ModelLibraryConfig.ParamConfig.Param param : params) {
            List<ModelLibraryConfig.ParamConfig.Param> typeParams = paramMap.computeIfAbsent(
                    param.getType(), k -> new ArrayList<>()
            );
            typeParams.removeIf(p -> StringUtils.equals(p.getLevel(), param.getLevel()));
            typeParams.add(param);
        }

        paramConfig.setParamMap(paramMap);
        config.setParamConfig(paramConfig);

        modelLibraryService.setConfig(libraryId, config);
    }

    @Override
    public void restoreParamConfig(ModelConfigRestoreRequest request) {
        Long libraryId = request.getLibraryId();

        ModelLibraryConfig config = modelLibraryService.getConfig(libraryId);
        if (config == null) {
            config = new ModelLibraryConfig();
        }

        ModelLibraryConfig.ParamConfig paramConfig = config.getParamConfig();
        if (paramConfig == null) {
            paramConfig = new ModelLibraryConfig.ParamConfig();
        }

        Map<String, List<ModelLibraryConfig.ParamConfig.Param>> paramMap = paramConfig.getParamMap();
        if (paramMap == null) {
            paramMap = new HashMap<>();
        }

        ClassPathResource resource = new ClassPathResource("module/library/default_model.vconfig");
        ModelLibraryConfig defaultConfig = JsonObjectUtil.readValue(resource, ModelLibraryConfig.class);

        ModelLibraryConfig.ParamConfig defaultParamConfig = defaultConfig.getParamConfig();
        if (defaultParamConfig == null) {
            return;
        }
        Map<String, List<ModelLibraryConfig.ParamConfig.Param>> defaultParamMap = defaultParamConfig.getParamMap();
        if (defaultParamMap == null) {
            return;
        }

        Set<String> types = request.getTypes();
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(types)) {
            return;
        }

        for (String type : types) {
            List<ModelLibraryConfig.ParamConfig.Param> defaultParams = defaultParamMap.get(type);
            paramMap.put(type, defaultParams);
        }

        paramConfig.setParamMap(paramMap);
        config.setParamConfig(paramConfig);

        modelLibraryService.setConfig(libraryId, config);
    }

    @Override
    public List<ModelLibraryConfig.ParamConfig.Param> getParamConfigByType(Long libraryId, String type) {
        ModelLibraryConfig config = modelLibraryService.getConfig(libraryId);
        if (config == null) {
            return null;
        }

        ModelLibraryConfig.ParamConfig paramConfig = config.getParamConfig();
        if (paramConfig == null) {
            return null;
        }

        Map<String, List<ModelLibraryConfig.ParamConfig.Param>> paramMap = paramConfig.getParamMap();
        if (paramMap == null) {
            return null;
        }

        if (StringUtils.isEmpty(type)) {
            List<ModelLibraryConfig.ParamConfig.Param> params = new ArrayList<>();
            paramMap.forEach((k, v) -> {
                for (ModelLibraryConfig.ParamConfig.Param param : v) {
                    param.setType(k);
                    params.add(param);
                }
            });
            return params;
        }

        return paramMap.get(type);
    }

    @Override
    public List<ParaModule> selectListByLibraryId(Long libraryId) {
        LambdaQueryWrapper<ParaModule> queryWrapper = Wrappers.lambdaQuery(ParaModule.class)
                .eq(ParaModule::getLibraryId, libraryId)
                .eq(ParaModule::getIsDeleted, "2");
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByLibraryUniqueId(String uniqueId) {
        LambdaQueryWrapper<ParaModule> queryWrapper = Wrappers.lambdaQuery(ParaModule.class)
                .eq(ParaModule::getLibraryUniqueId, uniqueId);
        remove(queryWrapper);
        paraModuleJsonService.deleteByLibraryUniqueId(uniqueId);
    }

}
