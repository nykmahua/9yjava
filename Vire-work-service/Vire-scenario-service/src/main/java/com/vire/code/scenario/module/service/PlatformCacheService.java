package com.vire.code.scenario.module.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.LineHandler;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.constant.ParamValueType;
import com.vire.code.scenario.module.entity.dto.*;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.ParaModuleJson;
import com.vire.code.scenario.module.entity.vo.UsedPlatformVo;
import com.vire.code.scenario.module.enums.ParaModuleIsDeletedEnum;
import com.vire.code.scenario.module.enums.SubmodulesEnum;
import com.vire.code.scenario.module.mapper.ParaModuleJsonMapper;
import com.vire.code.scenario.module.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import static com.vire.code.scenario.module.service.impl.ParaModuleServiceImpl.MODEL_PARSE_PREFIX;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/24 13:34
 */
@Service
@Slf4j
public class PlatformCacheService {

    @Autowired
    private IParaModuleService moduleService;

    @Autowired
    private IParaModuleJsonService moduleJsonService;

    @Autowired
    private ParaModuleJsonMapper paraModuleJsonMapper;

    @Autowired
    private IParaModuleJsonService paraModuleJsonService;

    @Autowired
    private NativeCacheService nativeCacheService;

    @Autowired
    private IModelLibraryService modelLibraryService;

    @Autowired
    private IModelCategoryFormService modelCategoryFormService;

    @Autowired
    @Lazy
    private IParaModuleService paraModuleService;


    public PlatformInfo getPlatformInfo(Long platformModelId) {
        ParaModuleJson paraModuleJson = moduleJsonService.getByModuleId(platformModelId);
        if (Objects.isNull(paraModuleJson)) {
            throw new ServiceException("未找到模型组件信息");
        }
        return JsonObjectUtil.readValue(paraModuleJson.getDetail(), PlatformInfo.class);
    }

    private ParaModule getParaModule(Long platformModelId) {
        return moduleService.checkParaModule(platformModelId);
    }

    private ModelLibrary checkLibraryExist(Long libraryId) {
        return modelLibraryService.checkLibrary(libraryId);
    }

    private void saveInternal(Long platformModelId, ParaModule paraModule, PlatformInfo platformInfo, String commitMsg) {
        Long libraryId = paraModule.getLibraryId();
        log.debug("平台保存开始, modelId:{}, libraryId:{}", platformModelId, libraryId);

        // 更新EP_PARA_MODULE_JSON的指定平台的数据
        updateModelComponentCacheToDb(platformInfo, platformModelId);
    }

    /**
     * 获取组件信息，包含从原生类中查找
     *
     * @return
     */
    private ComponentInfo obtainMountComponentJsonInfoIncludeNative(Long componentId, Long classificationId, String componentName) {
        if (Objects.nonNull(componentId)) {
            ParaModuleJson paraModuleJson = paraModuleJsonService.getByModuleId(componentId);
            if (Objects.nonNull(paraModuleJson)) {
                String detail = paraModuleJson.getDetail();
                if (StringUtils.isNotBlank(detail)) {
                    return JsonObjectUtil.readValue(detail, ComponentInfo.class);
                }
            }
        }

        // native

        // Native集成模型(在分类表中，该分类有具体的JSON值)
        if (Objects.nonNull(classificationId)) {
            ModelCategoryForm modelCategoryForm = modelCategoryFormService.getById(classificationId);
            if (Objects.nonNull(modelCategoryForm) && CommonConstants.TRUE.equals(modelCategoryForm.getIsIntegration())) {
                String moduleJson = modelCategoryForm.getJson();
                if (StringUtils.isNotBlank(moduleJson)) {
                    return JsonObjectUtil.readValue(moduleJson, ComponentInfo.class);
                }
            }
        }
        // 从基类信息中查询
        ComponentInfo componentInfo = nativeCacheService.getBaseComponentInfo(componentName);
        if (Objects.nonNull(componentInfo)) {
            return componentInfo;
        }
        throw new ServiceException("未找到组件信息");
    }

    public ComponentInfo obtainMountComponentJsonInfoIncludeNative(boolean isNative, String componentName, String componentType, Long libraryId) {
        if (isNative) {
            // 先尝试找集成模型
            List<ModelCategoryForm> list = modelCategoryFormService.list(new LambdaQueryWrapper<ModelCategoryForm>()
                    .eq(ModelCategoryForm::getLibraryId, libraryId)
                    .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE)
                    .eq(ModelCategoryForm::getType, componentName)
                    .eq(ModelCategoryForm::getIsIntegration, CommonConstants.TRUE));
            if (CollectionUtil.isNotEmpty(list)) {
                ModelCategoryForm modelCategoryForm = list.get(0);
                String json = modelCategoryForm.getJson();
                if (StringUtils.isNotBlank(json)) {
                    return JsonObjectUtil.readValue(json, ComponentInfo.class);
                }
            }

            // 从原生类信息中查询
            ComponentInfo componentInfo = nativeCacheService.getBaseComponentInfo(componentName);
            if (Objects.nonNull(componentInfo)) {
                return componentInfo;
            }
        } else {
            // 模型
            String json = paraModuleJsonMapper.selectByComponentName(libraryId, componentName, componentType);
            if (StringUtils.isNotBlank(json)) {
                return JsonObjectUtil.readValue(json, ComponentInfo.class);
            }
        }
        throw new ServiceException("未找到组件信息");
    }

    /**
     * 获取待挂载的组件的集成模型信息
     *
     * @param classificationId 待挂载的组件的模型分类ID（挂载为分类时传入）
     * @param componentId      待挂载的组件的组件ID(挂载为组件模型时传入)
     * @return
     */
    private IntegrationModelDto obtainMountComponentIntegrationInfo(Long classificationId, Long componentId) {
        IntegrationModelDto integrationModelDto = new IntegrationModelDto();
        if (Objects.nonNull(classificationId)) {
            ModelCategoryForm modelCategoryForm = modelCategoryFormService.getById(classificationId);
            if (Objects.nonNull(modelCategoryForm)) {
                integrationModelDto.setNative(true);
                integrationModelDto.setIntegration(CommonConstants.TRUE.equals(modelCategoryForm.getIsIntegration()));
                integrationModelDto.setCategoryForm(modelCategoryForm);
                return integrationModelDto;
            }
        }

        if (Objects.nonNull(componentId)) {
            ParaModule paraModule = moduleService.getById(componentId);
            if (Objects.nonNull(paraModule)) {
                integrationModelDto.setNative(false);
                integrationModelDto.setParaModule(paraModule);
                integrationModelDto.setIntegration(CommonConstants.TRUE.equals(paraModule.getIsIntegration()));
                return integrationModelDto;
            }
        }

        throw new ServiceException("未找到组件信息");
    }

    /**
     * 获取挂载组件的信息
     *
     * @param isNative      挂载组件是否为原生组件的实例
     * @param componentName 挂载组件的组件模型的名称
     * @param componentType 挂载组件的组件模型的类型
     * @param libraryId     模型库ID
     * @return
     */
    private IntegrationModelDto obtainMountComponentIntegrationInfo(boolean isNative, String componentName, String componentType, Long libraryId) {
        IntegrationModelDto integrationModelDto = new IntegrationModelDto();
        if (isNative) {
            integrationModelDto.setNative(true);
            List<ModelCategoryForm> list = modelCategoryFormService.list(new LambdaQueryWrapper<ModelCategoryForm>()
                    .eq(ModelCategoryForm::getType, componentName)
                    .eq(ModelCategoryForm::getLibraryId, libraryId)
                    .eq(ModelCategoryForm::getIsDeleted, CommonConstants.FALSE));
            if (CollectionUtil.isNotEmpty(list)) {
                ModelCategoryForm modelCategoryForm = list.get(0);
                integrationModelDto.setIntegration(CommonConstants.TRUE.equals(modelCategoryForm.getIsIntegration()));
                integrationModelDto.setCategoryForm(modelCategoryForm);
                return integrationModelDto;
            }

            // 从原生类信息中查询
            ComponentInfo componentInfo = nativeCacheService.getBaseComponentInfo(componentName);
            if (Objects.nonNull(componentInfo)) {
                integrationModelDto.setIntegration(false);
                return integrationModelDto;
            }
        } else {
            // 模型
            integrationModelDto.setNative(false);
            // 同一个类型下组件模型的名称不能重复
            ParaModule one = moduleService.getOne(new LambdaQueryWrapper<ParaModule>()
                    .eq(ParaModule::getIsDeleted, ParaModuleIsDeletedEnum.NO.getCode())
                    .eq(ParaModule::getLibraryId, libraryId)
                    .eq(ParaModule::getModule, componentName)
                    .eq(ParaModule::getType, componentType));
            if (Objects.nonNull(one)) {
                integrationModelDto.setIntegration(CommonConstants.TRUE.equals(one.getIsIntegration()));
                integrationModelDto.setParaModule(one);
                return integrationModelDto;
            }
        }
        throw new ServiceException("未找到组件信息");
    }

    public void addComponent(Long platformModelId, PlatformAddComponentReq req) {
        Long libraryId = req.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        log.debug("平台添加组件, 平台模型ID:{}, 模型库ID:{}, 平台名称:{}, 组件名称:{}, 组件类型:{}",
                platformModelId, libraryId, req.getPlatformName(), req.getComponentCustomName(), req.getComponentName());

        // 模型库主缓存
        String dbRoot = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        ParaModule paraModule = getParaModule(platformModelId);
        PlatformInfo platformInfo = getPlatformInfo(platformModelId);

        String tgtPlatType = platformInfo.getParaModule().getModule();
        // 使用缓存中的平台路径
        String sourceFile = platformInfo.getParaModule().getSourceFile();
        String tgtPlatPath = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();
        String tgtComponentName = req.getComponentCustomName();
        String tgtComponentType = req.getComponentName();
        String platformModelName = paraModule.getModule();

        // 获取添加组件的原信息
        ComponentInfo componentInfo = obtainMountComponentJsonInfoIncludeNative(req.getComponentId(), req.getClassificationId(), req.getComponentName());
        String componentType = componentInfo.getParaModule().getType();

        // 获取对应的组件模型，如果添加的是分类上的模型，则返回null
        IntegrationModelDto integrationModelDto = obtainMountComponentIntegrationInfo(req.getClassificationId(), req.getComponentId());
        boolean isIntegration = integrationModelDto.isIntegration();
        boolean isNative = integrationModelDto.isNative();

        // 添加前校验
        addComponentToPlatformCheck(platformInfo, componentType, tgtComponentName);

        // 将componentInfo生成至数据文件
        String randomCachePath = LocalCacheUtil.genModelCommonCacheRandomPath("PlatformAddComponent");
        String dbJsonFilePath = generateComponentJsonFile(randomCachePath, JSON.toJSONString(componentInfo));
        // 调用exe执行
        try {
            String targetComponentName = tgtComponentName;
            String targetComponentType = tgtComponentType;
            // 是目标特性的时候, 只有类型名
            if (ComponentTypeUtil.isSignature(componentType)) {
                targetComponentName = tgtComponentType;
                targetComponentType = componentType;

                // 自定义名称就是类型名
                tgtComponentName = tgtComponentType;
            }
            log.debug("平台添加组件, 调用dll执行组件添加, 平台名称:{}, 模型库目录:{}, 组件json文件位置:{}, 平台类型:{}, 平台路径:{}, 组件名称:{}, 组件类型:{}",
                    platformModelName, dbRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath,
                    targetComponentName, targetComponentType);
            ComponentInfo targetComponentInfo = componentInfo;
            boolean isComponentModelData = true;
            if (isIntegration) {
                ModelCategoryForm integrationCategory;
                if (isNative) {
                    integrationCategory = integrationModelDto.getCategoryForm();
                } else {
                    // 通过模型的分类获取到分类
                    String classification = integrationModelDto.getParaModule().getClassification();
                    integrationCategory = modelCategoryFormService.findIntegrationCategory(classification, libraryId);
                }

                String[] split = integrationCategory.getEnginePath().split("\\.");
                PlatformComponentOperUtil.addIntegrationComponent(dbRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, targetComponentName, targetComponentType, split[split.length - 2]);
            } else {
                ComponentInfo addComponentInfo = PlatformComponentOperUtil.addComponent(dbRoot, dbJsonFilePath, tgtPlatType, tgtPlatPath, targetComponentName, targetComponentType);
                // 成功后进行回写
                if (Objects.nonNull(addComponentInfo)) {
                    targetComponentInfo = addComponentInfo;
                    isComponentModelData = false;
                }
            }
            // 成功后进行回写
            addComponentToPlatformInCache(platformInfo, targetComponentInfo, isComponentModelData, tgtComponentName, isNative, isIntegration);
        } finally {
            FileUtil.del(randomCachePath);
        }

        String commitMsg = "平台【" + paraModule.getModule() + "】添加组件【" + req.getComponentCustomName() + "】";
        saveInternal(platformModelId, paraModule, platformInfo, commitMsg);
    }

    public void delComponent(Long platformModelId, PlatformDelComponentReq req) {
        Long libraryId = req.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        log.debug("平台删除组件, 平台模型ID:{}, 模型库ID:{}, 平台名称:{}, 组件名称:{}, 组件类型:{}",
                platformModelId, libraryId, req.getPlatformName(), req.getComponentCustomName(), req.getComponentName());
        checkLibraryExist(libraryId);

        PlatformInfo platformInfo = getPlatformInfo(platformModelId);
        ParaModule paraModule = getParaModule(platformModelId);
        String dbRoot = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        String tgtPlatType = platformInfo.getParaModule().getModule();
        String sourceFile = platformInfo.getParaModule().getSourceFile();
        String tgtPlatPath = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();
        String tgtComponentName = req.getComponentCustomName();
        String componentName = req.getComponentName();
        String platformName = paraModule.getModule();

        Map<String, String> componentParentFileInPlatform = ModelLibraryUtil.getComponentParentFileInPlatform(platformInfo);
        String parentFileJsonStr = JSON.toJSONString(componentParentFileInPlatform);

        ComponentInfo componentInfo = obtainMountComponentJsonInfoIncludeNative(req.getNativeComponent(), componentName, req.getType(), libraryId);

        IntegrationModelDto integrationModelDto = obtainMountComponentIntegrationInfo(req.getNativeComponent(), componentName, req.getType(), libraryId);
        boolean isIntegration = integrationModelDto.isIntegration();

        // 调用exe执行文件级别的删除组件
        log.debug("平台删除组件, 调用dll执行组件删除, 平台名称:{}, 模型库目录:{}, 平台类型:{}, 平台路径:{}, 组件名称:{}",
                platformName, dbRoot, tgtPlatType, tgtPlatPath, tgtComponentName);
        if (isIntegration) {
            PlatformComponentOperUtil.delIntegrationComponent(dbRoot, parentFileJsonStr, tgtPlatType, tgtPlatPath, tgtComponentName);
        } else {
            PlatformComponentOperUtil.delComponent(dbRoot, parentFileJsonStr, tgtPlatType, tgtPlatPath, tgtComponentName);
        }

        // 内存中的组件信息删除
        delComponentToPlatformInCache(platformInfo, componentInfo, tgtComponentName);
        String commitMsg = "平台【" + paraModule.getModule() + "】删除组件【" + req.getComponentCustomName() + "】";
        saveInternal(platformModelId, paraModule, platformInfo, commitMsg);
    }

    public void addInternalLink(Long platformModelId, PlatformAddInternalLinkReq req) {
        Long libraryId = req.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        String srcComponentName = req.getSrcComponentName();
        String tgtComponentName = req.getTgtComponentName();
        checkLibraryExist(libraryId);
        log.debug("平台添加内部链接, 平台模型ID:{}, 模型库ID:{}, 源组件名称:{}, 目标组件名称:{}",
                platformModelId, libraryId, srcComponentName, tgtComponentName);
        PlatformInfo platformInfo = getPlatformInfo(platformModelId);
        ParaModule paraModule = getParaModule(platformModelId);

        String dbRoot = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        String tgtPlatType = platformInfo.getParaModule().getModule();
        String platformCacheLocalPath = platformInfo.getLocalPath();
        String sourceFile = platformInfo.getParaModule().getSourceFile();
        String tgtPlatPath = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();

        addInternalLinkCheck(platformInfo, srcComponentName, tgtComponentName);

        PlatformComponentOperUtil.addInternalLink(dbRoot, tgtPlatType, tgtPlatPath, srcComponentName, tgtComponentName);

        addInternalLinkToPlatformInCache(platformInfo, srcComponentName, tgtComponentName);
        String commitMsg = "平台【" + paraModule.getModule() + "】添加内部链接【" + srcComponentName + "】-【" + tgtComponentName + "】";
        saveInternal(platformModelId, paraModule, platformInfo, commitMsg);
    }

    public void delInternalLink(Long platformModelId, PlatformDelInternalLinkReq req) {
        Long libraryId = req.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        String srcComponentName = req.getSrcComponentName();
        String tgtComponentName = req.getTgtComponentName();
        checkLibraryExist(libraryId);

        log.debug("平台删除内部链接, 平台模型ID:{}, 模型库ID:{}, 源组件名称:{}, 目标组件名称:{}", platformModelId, libraryId, srcComponentName, tgtComponentName);

        PlatformInfo platformInfo = getPlatformInfo(platformModelId);
        ParaModule paraModule = getParaModule(platformModelId);
        String dbRoot = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        String tgtPlatType = platformInfo.getParaModule().getModule();
        String sourceFile = platformInfo.getParaModule().getSourceFile();
        String tgtPlatPath = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();

        PlatformComponentOperUtil.delInternalLink(dbRoot, tgtPlatType, tgtPlatPath, srcComponentName, tgtComponentName);

        delInternalLinkToPlatformInCache(platformInfo, srcComponentName, tgtComponentName);
        String commitMsg = "平台【" + paraModule.getModule() + "】删除内部链接【" + srcComponentName + "】-【" + tgtComponentName + "】";
        saveInternal(platformModelId, paraModule, platformInfo, commitMsg);
    }

    public List<ModuleParameterInfo> editComponentParam(Long platformModelId, PlatformEditComponentParamReq req) {
        Long libraryId = req.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        String tgtComponentName = req.getTgtComponentName();
        String tgtParamName = req.getTgtParamName();
        String tgtParamVal = req.getTgtParamVal();
        String tgtParamUnit = req.getTgtParamUnit();
        String tgtParamLevel = req.getTgtParamLevel();
        checkLibraryExist(libraryId);

        log.debug("平台编辑组件参数, 平台模型ID:{}, 模型库ID:{}, 目标组件名称:{}, 参数名称:{}, 参数值:{}, level:{}",
                platformModelId, libraryId, tgtComponentName, tgtParamName, tgtParamVal, tgtParamLevel);

        PlatformInfo platformInfo = getPlatformInfo(platformModelId);
        ParaModule paraModule = getParaModule(platformModelId);

        boolean editPlatParam = StringUtils.isBlank(tgtComponentName);

        // 在当前平台信息里获取组件实例的参数信息
        ComponentInfo componentInfo = findPlatformComponentInfo(platformInfo, tgtComponentName, req.getTgtComponentType());
        if (Objects.isNull(componentInfo)) {
            throw new ServiceException("未找到参数信息");
        }
        ModuleParameterInfo currentParameterInfo = null;
        for (ModuleParameterInfo parameterInfo : componentInfo.getModuleParameters()) {
            if (parameterInfo.getLevel().equals(tgtParamLevel)) {
                currentParameterInfo = parameterInfo;
                break;
            }
        }
        if (Objects.isNull(currentParameterInfo)) {
            throw new ServiceException("未找到参数信息");
        }

        ModuleParameterInfo parentParameterInfo = null;
        boolean isRemove = StringUtils.isBlank(tgtParamVal);
        Integer hasEdit;
        boolean isInherited = isRemove;

        if (editPlatParam) {
            hasEdit = isRemove ? CommonConstants.FALSE : CommonConstants.TRUE;
        } else {
            // 寻找组件实例的原类型组件的参数信息
            Boolean nativeComponent = componentInfo.getNativeComponent();
            String componentName = componentInfo.getParaModule().getParentType();
            ComponentInfo parentComponentInfo = obtainMountComponentJsonInfoIncludeNative(nativeComponent, componentName, componentInfo.getParaModule().getType(), libraryId);
            for (ModuleParameterInfo parameterInfo : parentComponentInfo.getModuleParameters()) {
                String level = parameterInfo.getLevel();
                if (StringUtils.isBlank(level)) {
                    if (parameterInfo.getName().equals(tgtParamName)) {
                        parentParameterInfo = parameterInfo;
                        break;
                    }
                } else {
                    if (parameterInfo.getLevel().equals(tgtParamLevel)) {
                        parentParameterInfo = parameterInfo;
                        break;
                    }
                }
            }
            if (Objects.isNull(parentParameterInfo)) {
                throw new ServiceException("未在组件模型中找到参数信息");
            }
            if (nativeComponent) {
                hasEdit = isRemove ? CommonConstants.FALSE : CommonConstants.TRUE;
            } else {
                hasEdit = isRemove ? parentParameterInfo.getHasEdited() : CommonConstants.TRUE;
            }
        }

        String dbRoot = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        String tgtPlatType = platformInfo.getParaModule().getModule();
        String sourceFile = platformInfo.getParaModule().getSourceFile();
        String tgtPlatPath = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();

        // 这里的tgtComponentVal是带了单位的
        String unit = currentParameterInfo.getUnit();
        String valueType = currentParameterInfo.getValueType();

        tgtParamVal = StringUtils.isBlank(tgtParamVal) ? "" : tgtParamVal;
        tgtParamUnit = StringUtils.isBlank(tgtParamUnit) ? "" : tgtParamUnit;
        String targetValue;
        if (ParamValueType.SINGLE_VALUE_TYPE.contains(valueType)) {
            targetValue = tgtParamVal;
        } else {
            targetValue = tgtParamVal + " " + tgtParamUnit;
        }
        String label = currentParameterInfo.getLabel();
        PlatformComponentOperUtil.editComponentParam(label, dbRoot, tgtPlatType, tgtPlatPath, tgtComponentName, tgtParamName, targetValue, tgtParamLevel);

        editPlatformComponentParamInCache(currentParameterInfo, tgtParamVal, tgtParamUnit, tgtParamLevel, hasEdit, isInherited);
        if (isRemove && !editPlatParam) {
            // 进行修改, 当组件的参数被移除后，只能使用父类的参数值
            currentParameterInfo.setValue(parentParameterInfo.getValue());
            currentParameterInfo.setUnit(parentParameterInfo.getUnit());
            currentParameterInfo.setLevel(parentParameterInfo.getLevel());
        }
        String commitMsg = "平台【" + paraModule.getModule() + "】编辑组件【" + tgtComponentName + "】参数";
        saveInternal(platformModelId, paraModule, platformInfo, commitMsg);
        return findPlatformComponentParameters(platformInfo, tgtComponentName, req.getTgtComponentType());
    }

    public ObjectNode rcs(SignatureForm signatureForm) {
        String rcs = LocalCacheUtil.genModelCommonCacheRandomPath("Rcs");
        String rcsFile = Paths.get(rcs, "rcs.json").toAbsolutePath().toString();
        try {
            String localPath = modelLibraryService.getModuleLibraryLocalPath(signatureForm.getLibraryId());
            // 使用缓存中的平台路径
            String tgtPlatPath = Paths.get(localPath, signatureForm.getModulePath()).toAbsolutePath().toString();
            ModelImportUtil.ParseSignature(localPath, tgtPlatPath, signatureForm.getTgtSigType(), signatureForm.getTgtSigName(), rcsFile);
            return JsonObjectUtil.readValue(FileUtil.readString(rcsFile, StandardCharsets.UTF_8), ObjectNode.class);
        } catch (Exception e) {
            log.error("目标特性[异常信息]", e);
            throw new ServiceException("目标特性生成失败");
        } finally {
            try {
                FileUtil.del(rcsFile);
            } catch (Exception ignore) {

            }
        }
    }

    public void editRcs(Long platformModelId, EditSigInfo sigInfo) {
        Long libraryId = sigInfo.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        String tgtSigType = sigInfo.getTgtSigType();
        String tgtSigName = sigInfo.getTgtSigName();
        String jsonData = sigInfo.getJsonData();
        checkLibraryExist(libraryId);

        log.debug("平台编辑组件目标特性参数, 平台模型ID:{}, 模型库ID:{}, 目标特性类型:{}, 目标特性名称:{}, 参数内容:{}", platformModelId, libraryId, tgtSigType, tgtSigName, jsonData);

        PlatformInfo platformInfo = getPlatformInfo(platformModelId);
        ComponentInfo componentInfo = findPlatformComponentInfo(platformInfo, tgtSigName, tgtSigType);
        if (Objects.isNull(componentInfo)) {
            throw new ServiceException("未找到参数信息");
        }
        Boolean nativeComponent = componentInfo.getNativeComponent();
        String componentName = componentInfo.getParaModule().getParentType();
        ComponentInfo parentComponentInfo = obtainMountComponentJsonInfoIncludeNative(nativeComponent, componentName, componentInfo.getParaModule().getType(), libraryId);

        ParaModule paraModule = getParaModule(platformModelId);
        String dbRoot = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        String sourceFile = parentComponentInfo.getParaModule().getSourceFile();
        // tgtPlatPath为实际的目标特性模型所在的文件, 非平台文件
        String tgtPlatPath = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();

        PlatformComponentOperUtil.editSigInfo(dbRoot, tgtPlatPath, tgtSigType, tgtSigName, jsonData);

        String commitMsg = "平台【" + paraModule.getModule() + "】编辑目标特性【" + tgtSigName + "】参数";
        saveInternal(platformModelId, paraModule, platformInfo, commitMsg);
    }


    public void updateModelComponentCacheToDb(PlatformInfo platformInfoCache, Long currentModelId) {
        log.debug("平台缓存保存, 更新平台缓存信息至数据库, 平台ID:{}, 平台缓存数据:{}", currentModelId, JsonObjectUtil.toJsonString(platformInfoCache));
        ParaModuleJson oldModuleJson = moduleJsonService.getByModuleId(currentModelId);
        ParaModuleJson update = new ParaModuleJson();
        update.setId(oldModuleJson.getId());
        update.setModuleId(currentModelId);
        update.setDetail(JsonObjectUtil.toJsonString(platformInfoCache));
        moduleJsonService.updateById(update);
    }

    /**
     * 检查该组件是否能添加到指定平台中
     *
     * @param platformInfo
     * @param componentType
     * @param componentCustomName
     */
    private void addComponentToPlatformCheck(PlatformInfo platformInfo, String componentType,
                                             String componentCustomName) {
        String componentMapName = ComponentTypeUtil.getComponentTypeName(componentType);
        Map<String, List<ComponentInfo>> componentMap = platformInfo.getComponent();
        if (Objects.isNull(componentMap)) {
            return;
        }
        List<ComponentInfo> componentInfos = componentMap.get(componentMapName);
        if (Objects.nonNull(componentInfos)) {
            // 运动组件只能存在一个
            if (SubmodulesEnum.MOVER.getCode().equals(componentMapName) && componentInfos.size() > 0) {
                throw new ServiceException("已存在运动组件，不允许再次添加");
            }
            // 其他组件里同类型只能存在一个
            if (ComponentTypeUtil.isOtherComponent(componentMapName)) {
                for (ComponentInfo info : componentInfos) {
                    ParaModuleInfo paraModule = info.getParaModule();
                    if (Objects.nonNull(paraModule) && componentType.equals(paraModule.getType())) {
                        throw new ServiceException("该类型组件已存在");
                    }
                }
            }
        }
        Collection<List<ComponentInfo>> values = componentMap.values();
        // 在所有组件中检查是否存在同名
        for (List<ComponentInfo> infos : values) {
            for (ComponentInfo info : infos) {
                ParaModuleInfo paraModule = info.getParaModule();
                if (Objects.nonNull(paraModule) && componentCustomName.equals(paraModule.getModule())) {
                    throw new ServiceException("组件名称已存在");
                }
            }
        }
    }

    /**
     * 生成组件的json文件
     *
     * @param localPath
     * @param componentContent
     * @return
     */
    private String generateComponentJsonFile(String localPath, String componentContent) {
        ModelLibraryInfo modelLibraryInfo = new ModelLibraryInfo();
        modelLibraryInfo.setComponentTypes(new ArrayList<>());
        ComponentInfo componentInfo = JsonObjectUtil.readValue(componentContent, ComponentInfo.class);
        componentInfo.setModuleParameters(null);
        modelLibraryInfo.getComponentTypes().add(componentInfo);
        String s = JsonObjectUtil.toJsonString(modelLibraryInfo);

        String uuid = UUID.fastUUID().toString(true);
        String destFilePath = Paths.get(localPath, uuid + ".json").toAbsolutePath().toString();
        FileUtil.writeBytes(s.getBytes(StandardCharsets.UTF_8), destFilePath);
        return destFilePath;
    }


    /**
     * 将组件添加到对应的平台缓存中
     *
     * @param platformInfo
     * @param componentInfo
     * @param componentCustomName
     */
    private void addComponentToPlatformInCache(PlatformInfo platformInfo, ComponentInfo componentInfo, boolean isComponentModelData,
                                               String componentCustomName, boolean isNative, boolean isIntegration) {
        String moduleType = componentInfo.getParaModule().getType();
        String componentMapName = ComponentTypeUtil.getComponentTypeName(moduleType);
        Map<String, List<ComponentInfo>> componentMap = platformInfo.getComponent();
        if (Objects.isNull(componentMap)) {
            componentMap = new HashMap<>();
            platformInfo.setComponent(componentMap);
        }
        List<ComponentInfo> componentInfos = componentMap.get(componentMapName);
        if (Objects.isNull(componentInfos)) {
            componentInfos = new ArrayList<>();
            componentMap.put(componentMapName, componentInfos);
        }
        // 进行简单参数设置
        ComponentInfo tmpComponentInfo = JsonObjectUtil.readValue(JsonObjectUtil.toJsonString(componentInfo), ComponentInfo.class);

        ParaModuleInfo paraModule = tmpComponentInfo.getParaModule();
        if (isComponentModelData) {
            // 组件的类型
            paraModule.setParentType(paraModule.getModule());
        }

        // 组件在平台中的名称
        paraModule.setModule(componentCustomName);
        // 平台组件的sourceFile跟随平台
        paraModule.setSourceFile(platformInfo.getParaModule().getSourceFile());

        tmpComponentInfo.setNativeComponent(isNative);
        tmpComponentInfo.setIntegration(isIntegration);

        List<ModuleParameterInfo> moduleParameters = tmpComponentInfo.getModuleParameters();
        moduleParameters = Objects.isNull(moduleParameters) ? new ArrayList<>() : moduleParameters;
        tmpComponentInfo.setModuleParameters(moduleParameters);
        for (ModuleParameterInfo parameterInfo : moduleParameters) {
            // 挂载的组件参数初始默认无值
            parameterInfo.setIsInherited(true);
        }
        componentInfos.add(tmpComponentInfo);
    }

    private void delComponentToPlatformInCache(PlatformInfo platformInfo, ComponentInfo componentInfo, String componentCustomName) {
        String moduleType = componentInfo.getParaModule().getType();
        String componentMapName = ComponentTypeUtil.getComponentTypeName(moduleType);
        Map<String, List<ComponentInfo>> componentMap = platformInfo.getComponent();
        if (Objects.isNull(componentMap)) {
            return;
        }
        List<ComponentInfo> componentInfos = componentMap.get(componentMapName);
        if (Objects.nonNull(componentInfos)) {
            // 找到指定的组件进行删除
            componentInfos = componentInfos.stream()
                    .filter(info -> !info.getParaModule().getModule().equals(componentCustomName))
                    .collect(Collectors.toList());
            componentMap.put(componentMapName, componentInfos);
        }

        // 移除internalLinks
        List<ComponentLinkInfo> internalLinks = platformInfo.getParaModule().getInternalLinks();
        if (CollectionUtil.isEmpty(internalLinks)) {
            return;
        }
        List<ComponentLinkInfo> tmpList = internalLinks.stream().filter(link -> {
            return !link.getReciver().equals(componentCustomName) && !link.getTrans().equals(componentCustomName);
        }).collect(Collectors.toList());
        platformInfo.getParaModule().setInternalLinks(tmpList);
    }

    /**
     * 1、检查srcComponentName和tgtComponentName是否存在
     * 2、检查是否已存在内部链接
     *
     * @param platformInfoCache
     * @param srcComponentName
     * @param tgtComponentName
     */
    private void addInternalLinkCheck(PlatformInfo platformInfoCache, String srcComponentName, String tgtComponentName) {

        Map<String, List<ComponentInfo>> component = platformInfoCache.getComponent();
        if (CollectionUtil.isEmpty(component)) {
            log.error("当前平台的组件列表为空, 平台数据:{}", JsonObjectUtil.toJsonString(platformInfoCache));
            throw new ServiceException("当前平台不应存在该内部链接");
        }
        Set<String> candidateNameSet = component.values().parallelStream().flatMap(Collection::stream)
                .filter(componentInfo -> {
                    String module = componentInfo.getParaModule().getModule();
                    return module.equals(srcComponentName) || module.equals(tgtComponentName);
                }).map(componentInfo -> componentInfo.getParaModule().getModule()).collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(candidateNameSet) || candidateNameSet.size() != 2) {
            // 在组件列表中找不到指定的源组件或目标组件
            log.error("当前平台的组件列表中未全部包含内部链接的源组件和目标组件, 平台数据:{}", JsonObjectUtil.toJsonString(platformInfoCache));
            throw new ServiceException("当前平台不应存在该内部链接");
        }

        List<ComponentLinkInfo> internalLinks = platformInfoCache.getParaModule().getInternalLinks();
        if (CollectionUtil.isEmpty(internalLinks)) {
            return;
        }

        // 检查是否已存在同名的内部链接
        Optional<ComponentLinkInfo> findAny = internalLinks.parallelStream().filter(link -> {
            String reciver = link.getReciver();
            String trans = link.getTrans();
            return reciver.equals(tgtComponentName) && trans.equals(srcComponentName);
        }).findAny();
        if (findAny.isPresent()) {
            log.error("当前平台的内部链接中已包含此内部链接, 平台数据:{}", JsonObjectUtil.toJsonString(platformInfoCache));
            // 如果已经包含了从srcComponentName->tgtComponentName则不允许添加
            throw new ServiceException("当前平台已包含该内部链接，不允许添加");
        }
    }

    /**
     * 平台缓存中添加内部链接
     *
     * @param platformInfoCache
     * @param srcComponentName
     * @param tgtComponentName
     */
    private void addInternalLinkToPlatformInCache(PlatformInfo platformInfoCache, String srcComponentName, String tgtComponentName) {
        List<ComponentLinkInfo> internalLinks = platformInfoCache.getParaModule().getInternalLinks();
        if (Objects.isNull(internalLinks)) {
            internalLinks = new ArrayList<>();
            platformInfoCache.getParaModule().setInternalLinks(internalLinks);
        }

        // 添加指定的内部链接
        internalLinks.add(new ComponentLinkInfo(tgtComponentName, srcComponentName));

    }

    /**
     * 平台缓存中删除内部链接
     *
     * @param platformInfoCache
     * @param srcComponentName
     * @param tgtComponentName
     */
    private void delInternalLinkToPlatformInCache(PlatformInfo platformInfoCache, String srcComponentName, String tgtComponentName) {
        List<ComponentLinkInfo> internalLinks = platformInfoCache.getParaModule().getInternalLinks();
        if (CollectionUtil.isEmpty(internalLinks)) {
            return;
        }

        // 删除指定的内部链接
        List<ComponentLinkInfo> targetList = internalLinks.stream()
                .filter(link -> !link.getTrans().equals(srcComponentName) || !link.getReciver().equals(tgtComponentName))
                .collect(Collectors.toList());
        platformInfoCache.getParaModule().setInternalLinks(targetList);
    }

    private void editPlatformComponentParamInCache(ModuleParameterInfo moduleParameterInfo,
                                                   String tgtParamVal, String tgtParamUnit, String tgtParamLevel,
                                                   Integer hasEdit, boolean isInherited) {
        // 进行修改
        moduleParameterInfo.setValue(tgtParamVal);
        moduleParameterInfo.setUnit(tgtParamUnit);
        moduleParameterInfo.setLevel(tgtParamLevel);
        moduleParameterInfo.setHasEdited(hasEdit);
        moduleParameterInfo.setIsInherited(isInherited);
    }


    private static List<ModuleParameterInfo> findPlatformComponentParameters(PlatformInfo platformInfoCache, String tgtComponentName, String tgtComponentType) {

        // tgtComponentName为空则修改的是平台的参数
        if (StringUtils.isBlank(tgtComponentName)) {
            // tgtComponentName为空，则为修改平台的参数
            return platformInfoCache.getModuleParameters();
        } else {
            // 否则修改的是平台的参数
            Map<String, List<ComponentInfo>> componentMap = platformInfoCache.getComponent();
            if (CollectionUtil.isEmpty(componentMap)) {
                return null;
            }

            String componentMapName = ComponentTypeUtil.getComponentTypeName(tgtComponentType);
            // 找到指定的参数
            List<ComponentInfo> componentInfos = componentMap.get(componentMapName);
            if (CollectionUtil.isEmpty(componentInfos)) {
                return null;
            }

            Optional<ComponentInfo> first = componentInfos.stream().filter(componentInfo -> {
                return tgtComponentName.equals(componentInfo.getParaModule().getModule());
            }).findFirst();
            if (!first.isPresent()) {
                return null;
            }

            ComponentInfo tgtComponentInfo = first.get();
            // 参数列表
            return tgtComponentInfo.getModuleParameters();
        }
    }

    private static ComponentInfo findPlatformComponentInfo(PlatformInfo platformInfoCache, String tgtComponentName, String tgtComponentType) {

        // tgtComponentName为空则修改的是平台的参数
        if (StringUtils.isBlank(tgtComponentName)) {
            // tgtComponentName为空，则为修改平台的参数
            return platformInfoCache;
        } else {
            // 否则修改的是平台的参数
            Map<String, List<ComponentInfo>> componentMap = platformInfoCache.getComponent();
            if (CollectionUtil.isEmpty(componentMap)) {
                return null;
            }

            String componentMapName = ComponentTypeUtil.getComponentTypeName(tgtComponentType);
            // 找到指定的参数
            List<ComponentInfo> componentInfos = componentMap.get(componentMapName);
            if (CollectionUtil.isEmpty(componentInfos)) {
                return null;
            }

            Optional<ComponentInfo> first = componentInfos.stream().filter(componentInfo -> tgtComponentName.equals(componentInfo.getParaModule().getModule())).findFirst();
            return first.orElse(null);
        }
    }

    /**
     * 组件模型编辑
     * 1、组件模型名称发生变化，对应的挂载在平台中的实例类型也会发生变化
     * 2、组件参数发生变化，对应挂载在平台中的实例的参数（继承的参数）也会发生变化
     *
     * @param req
     */
    @Transactional(rollbackFor = Exception.class)
    public synchronized void editComponent(EditComponentReq req) {
        Long libraryId = req.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        Long componentId = req.getComponentId();
        String described = req.getDescribed();
        String module = req.getModule();
        if (modelCategoryFormService.isKeyword(module)) {
            throw new ServiceException("修改的名称不能为内置关键字");
        }

        ModelLibrary library = checkLibraryExist(libraryId);
        String libraryUniqueId = library.getUniqueId();
        ParaModule componentModel = getParaModule(componentId);
        String oldModuleName = componentModel.getModule();
        boolean moduleNameChanged = StringUtils.isNotBlank(module) && !module.equals(oldModuleName);

        if (paraModuleService.checkDuplicate(module, componentModel.getType(), libraryId, componentId)) {
            throw new ServiceException("模型名称重复");
        }
        if (StringUtils.isNotBlank(described) && described.length() > 300) {
            throw new ServiceException("描述内容超出限制，请限定在300字以内");
        }

        ParaModuleJson componentInfo = moduleJsonService.getByModuleId(componentId);
        if (Objects.isNull(componentInfo)) {
            throw new ServiceException("未找到模型组件信息");
        }
        Long modelJsonId = componentInfo.getId();

        PlatformInfo componentJsonInfo = JsonObjectUtil.readValue(componentInfo.getDetail(), PlatformInfo.class);

        String moduleLibraryLocalPath = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        // 先将会改到的文件进行备份
        String uuid = UUID.randomUUID().toString(true);
        String sourceFile = componentJsonInfo.getParaModule().getSourceFile();
        String backDir = LocalCacheUtil.genLocalCache(uuid, moduleLibraryLocalPath, sourceFile);
        // 获取使用了该组件的平台
        List<UsedPlatformVo> usedPlatforms = paraModuleService.getUsedPlatforms(componentModel.getId());
        if (CollectionUtil.isNotEmpty(usedPlatforms)) {
            for (UsedPlatformVo usedPlatformVo : usedPlatforms) {
                LocalCacheUtil.genLocalCache(uuid, moduleLibraryLocalPath, usedPlatformVo.getPlatSourceFile());
            }
        }
        List<EditComponentReq.Param> params = req.getParams();
        Map<String, EditComponentReq.Param> paramMap = new HashMap<>();
        boolean paraEdit = false;
        // 修改组件模型的参数
        if (CollectionUtil.isNotEmpty(params)) {
            paraEdit = true;
            paramMap = params.stream().collect(Collectors.toMap(EditComponentReq.Param::getTgtParamName, a -> a, (a1, a2) -> a2));
        }

        // 写入依赖文件
        String cacheDirStr = LocalCacheUtil.genModelCommonCacheRandomPath(MODEL_PARSE_PREFIX);
        File setupFile = Paths.get(cacheDirStr, "setup.txt").toAbsolutePath().toFile();
        try {
            FileUtils.writeStringToFile(setupFile, "include_once " + sourceFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("文件写入错误", e);
            throw new ServiceException("文件写入错误");
        }
        List<String> fileList = getDependencyFileList(sourceFile, moduleLibraryLocalPath, cacheDirStr);

        try {
            // 修改组件模型的参数
            updateComponentModelParams(paraEdit, moduleLibraryLocalPath, params, componentJsonInfo, fileList);

            // 修改组件模型的基本信息
            updateComponentBaseInfo(moduleNameChanged, paraEdit, module, oldModuleName, componentModel.getType(), moduleLibraryLocalPath, usedPlatforms, paramMap, componentJsonInfo);

            // 进行组件模型的更新
            componentModel.setModule(module);
            componentModel.setDescribed(described);
            paraModuleService.updateById(componentModel);

            // 当前组件JSON信息的更新
            ParaModuleJson update = new ParaModuleJson();
            update.setId(modelJsonId);
            update.setModuleId(componentId);
            update.setDetail(JsonObjectUtil.toJsonString(componentJsonInfo));
            moduleJsonService.updateById(update);

        } catch (Throwable e) {
            try {
                // 发生异常将备份文件拷贝回模型库
                FileUtil.copyContent(FileUtil.file(backDir), FileUtil.file(moduleLibraryLocalPath), true);
            } catch (Exception exception) {
                log.error("编辑组件信息发生异常，回滚文件操作时发生异常", exception);
            }
            throw e;
        } finally {
            try {
                FileUtil.del(backDir);
            } catch (Exception ignore) {

            }
        }
    }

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
     * isInherited		hasEdited
     * 模型定义里存在的参数	    false			1
     * 模型定义里不存在的参数	true			0
     * <p>
     * 挂载的组件存在的参数	    false			1
     * 挂载的组件不存在的参数	true			parentEdited
     *
     * @param moduleNameChanged
     * @param paraEdit
     * @param module
     * @param oldModuleName
     * @param type
     * @param moduleLibraryLocalPath
     * @param usedPlatforms
     * @param paramMap
     * @param componentJsonInfo
     */
    private void updateComponentBaseInfo(boolean moduleNameChanged, boolean paraEdit,
                                         String module, String oldModuleName, String type, String moduleLibraryLocalPath,
                                         List<UsedPlatformVo> usedPlatforms, Map<String, EditComponentReq.Param> paramMap,
                                         PlatformInfo componentJsonInfo) {
        if (moduleNameChanged) {
            // 修改名称
            componentJsonInfo.getParaModule().setModule(module);
            String setupFile = Paths.get(moduleLibraryLocalPath, ModelLibraryUtil.SET_UP_FILE_NAME).toAbsolutePath().toString();
            if (!FileUtil.exist(setupFile)) {
                throw new ServiceException("模型库setup文件不存在");
            }
            PlatformComponentOperUtil.modelNameEditSimple(moduleLibraryLocalPath, setupFile, oldModuleName, module);
        }
        if (moduleNameChanged || paraEdit) {
            for (UsedPlatformVo usedPlatformVo : usedPlatforms) {
                Long platId = usedPlatformVo.getPlatId();
                ParaModuleJson platModelJson = paraModuleJsonService.getByModuleId(platId);
                Long jsonId = platModelJson.getId();
                PlatformInfo platModelJsonInfo = JsonObjectUtil.readValue(platModelJson.getDetail(), PlatformInfo.class);
                String componentTypeName = ComponentTypeUtil.getComponentTypeName(type);
                List<ComponentInfo> componentInfos = platModelJsonInfo.getComponent().get(componentTypeName);
                List<ComponentInfo> targetInfos = new ArrayList<>();
                for (ComponentInfo info : componentInfos) {
                    Boolean nativeComponent = info.getNativeComponent();
                    if (Objects.nonNull(nativeComponent) && nativeComponent) {
                        // 非原生组件
                        continue;
                    }
                    if (info.getParaModule().getParentType().equals(oldModuleName)) {
                        targetInfos.add(info);
                    }
                }
                // 当前平台组件未找到需要改动的已挂载实例
                if (CollectionUtil.isEmpty(targetInfos)) {
                    continue;
                }
                for (ComponentInfo info : targetInfos) {
                    if (moduleNameChanged) {
                        // 进行修改
                        info.getParaModule().setParentType(module);
                    }
                    if (paraEdit) {
                        List<ModuleParameterInfo> moduleParameters = info.getModuleParameters();

                        moduleParameters = CollectionUtil.isNotEmpty(moduleParameters) ? moduleParameters : new ArrayList<>();
                        for (ModuleParameterInfo parameterInfo : moduleParameters) {
                            // parameterInfo 平台挂载的组件的参数
                            String name = parameterInfo.getName();
                            Boolean inherited = parameterInfo.getIsInherited();
                            // param 组件模型的参数
                            EditComponentReq.Param param = paramMap.get(name);
                            if (inherited && Objects.nonNull(param)) {
                                boolean isRemove = StringUtils.isBlank(param.getTgtParamVal());
                                Integer parentHasEdit = isRemove ? CommonConstants.FALSE : CommonConstants.TRUE;
                                // 如果该参数是继承参数，并且组件改动了该参数的值，则组件实例该参数的值也需要发生变化
                                parameterInfo.setValue(param.getTgtParamVal());
                                parameterInfo.setUnit(param.getTgtParamUnit());
                                parameterInfo.setLevel(param.getTgtParamLevel());
                                parameterInfo.setHasEdited(parentHasEdit);
                            }
                        }
                    }
                }

                // 进行更新
                ParaModuleJson update = new ParaModuleJson();
                update.setId(jsonId);
                update.setModuleId(platId);
                update.setDetail(JsonObjectUtil.toJsonString(platModelJsonInfo));
                moduleJsonService.updateById(update);
            }
        }
    }

    private void updateComponentModelParams(boolean paraEdit, String dbRoot, List<EditComponentReq.Param> params, PlatformInfo componentJsonInfo, List<String> deps) {
        if (paraEdit) {
            String sourceFile = componentJsonInfo.getParaModule().getSourceFile();

            String uuid = UUID.fastUUID().toString(true);
            // 进行的拷贝
            String componentCacheLocalPath = LocalCacheUtil.genLocalCache(uuid, dbRoot, sourceFile);
            for (String dep : deps) {
                LocalCacheUtil.genLocalCache(uuid, dbRoot, dep);
            }
            String tgtPlatPath = Paths.get(componentCacheLocalPath, sourceFile).toAbsolutePath().toString();

            // 参数的编辑
            for (EditComponentReq.Param param : params) {
                String tgtParamName = param.getTgtParamName();
                String tgtParamVal = param.getTgtParamVal();
                String tgtParamUnit = param.getTgtParamUnit();
                String tgtParamLevel = param.getTgtParamLevel();
                String tgtCompType = componentJsonInfo.getParaModule().getModule();
                ModuleParameterInfo moduleParameterInfo = null;
                for (ModuleParameterInfo moduleParameter : componentJsonInfo.getModuleParameters()) {
                    String name = moduleParameter.getName();
                    String level = moduleParameter.getLevel();
                    if (tgtParamName.equals(name) && Objects.equals(level, tgtParamLevel)) {
                        moduleParameterInfo = moduleParameter;
                        break;
                    }
                }
                if (Objects.isNull(moduleParameterInfo)) {
                    throw new ServiceException("未找到参数信息");
                }

                // 这里的tgtComponentVal是带了单位的
                String valueType = moduleParameterInfo.getValueType();
                boolean isRemove = StringUtils.isBlank(tgtParamVal);
                Integer hasEdit = isRemove ? CommonConstants.FALSE : CommonConstants.TRUE;
                boolean isInherited = isRemove;

                tgtParamVal = StringUtils.isBlank(tgtParamVal) ? "" : tgtParamVal;
                tgtParamUnit = StringUtils.isBlank(tgtParamUnit) ? "" : tgtParamUnit;
                String targetValue;
                if (ParamValueType.SINGLE_VALUE_TYPE.contains(valueType)) {
                    targetValue = tgtParamVal;
                } else {
                    targetValue = tgtParamVal + " " + tgtParamUnit;
                }
                String label = moduleParameterInfo.getLabel();
                PlatformComponentOperUtil.editComponentSelfParam(label, dbRoot, tgtPlatPath, tgtCompType, tgtParamName, targetValue, tgtParamLevel);

                // 进行修改
                editPlatformComponentParamInCache(moduleParameterInfo, tgtParamVal, tgtParamUnit, tgtParamLevel, hasEdit, isInherited);
            }

            // 拷贝回模型库
            String targetFile = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();
            FileUtil.copy(tgtPlatPath, targetFile, true);
            try {
                FileUtil.del(componentCacheLocalPath);
            } catch (Exception ignore) {

            }
        }
    }

    public void loadDelComponent(Long platformModelId, PlatformDelComponentReq req) {
        Long libraryId = req.getLibraryId();
        ModelJniInvokeManager.setCurrentUsedModelLibraryId(libraryId);

        log.debug("平台删除组件, 平台模型ID:{}, 模型库ID:{}, 平台名称:{}, 组件名称:{}, 组件类型:{}",
                platformModelId, libraryId, req.getPlatformName(), req.getComponentCustomName(), req.getComponentName());
        checkLibraryExist(libraryId);

        PlatformInfo platformInfo = getPlatformInfo(platformModelId);
        ParaModule paraModule = getParaModule(platformModelId);
        String dbRoot = modelLibraryService.getModuleLibraryLocalPath(libraryId);

        String tgtPlatType = platformInfo.getParaModule().getModule();
        String sourceFile = platformInfo.getParaModule().getSourceFile();
        String tgtPlatPath = Paths.get(dbRoot, sourceFile).toAbsolutePath().toString();
        String tgtComponentName = req.getComponentCustomName();
        String componentName = req.getComponentName();
        String platformName = paraModule.getModule();

        Map<String, String> componentParentFileInPlatform = ModelLibraryUtil.getComponentParentFileInPlatform(platformInfo);
        String parentFileJsonStr = JSON.toJSONString(componentParentFileInPlatform);

        ComponentInfo componentInfo = obtainMountComponentJsonInfoIncludeNative(req.getNativeComponent(), componentName, req.getType(), libraryId);

        IntegrationModelDto integrationModelDto = obtainMountComponentIntegrationInfo(req.getNativeComponent(), componentName, req.getType(), libraryId);
        boolean isIntegration = integrationModelDto.isIntegration();

        // 调用exe执行文件级别的删除组件
        log.debug("平台删除组件, 调用dll执行组件删除, 平台名称:{}, 模型库目录:{}, 平台类型:{}, 平台路径:{}, 组件名称:{}",
                platformName, dbRoot, tgtPlatType, tgtPlatPath, tgtComponentName);
        if (isIntegration) {
            PlatformComponentOperUtil.delIntegrationComponent(dbRoot, parentFileJsonStr, tgtPlatType, tgtPlatPath, tgtComponentName);
        } else {
            PlatformComponentOperUtil.delComponent(dbRoot, parentFileJsonStr, tgtPlatType, tgtPlatPath, tgtComponentName);
        }

        // 内存中的组件信息删除
        delComponentToPlatformInCache(platformInfo, componentInfo, tgtComponentName);
        String commitMsg = "平台【" + paraModule.getModule() + "】删除组件【" + req.getComponentCustomName() + "】";
        saveInternal(platformModelId, paraModule, platformInfo, commitMsg);

    }
}
