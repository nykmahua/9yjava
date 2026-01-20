package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.scenario.module.entity.model.*;
import com.vire.code.scenario.module.entity.vo.core.PlatformComponentInfoVO;
import com.vire.code.scenario.module.service.*;
import com.vire.code.scenario.scenario.utils.CollUtils;
import com.vire.code.scenario.scenario.utils.StrUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InnerModelServiceImpl implements IInnerModelService {

    @Resource
    private IModelService modelService;

    @Resource
    private IModelParamService modelParamService;

    @Resource
    private IModelTypeService modelTypeService;

    @Resource
    private IPlatTypeService platTypeService;

    @Resource
    private IPlatParamService platParamService;

    @Resource
    private IPlatComponentService platComponentService;

    @Resource
    private IResourceService resourceService;

    @Resource
    private IPlatComponentInternalLinkService platComponentInternalLinkService;


    @Override
    public ModelVO getModelAll() {
        List<PlatType> platTypeList = platTypeService.selectListNotTemplate();

        List<Model> modelList = modelService.selectListNotTemplate();
        // 获取模型 ID
        List<Long> modelIdList = CollUtils.mapToList(modelList, Model::getId);
        // 获取模型类型 ID
        List<Long> typeIdList = CollUtils.mapToList(modelList, Model::getTypeId);
        // 获取模型参数
        Map<Long,List<ModelParam>> modelParamMap = modelParamService.selectMapByModelId(modelIdList);
        // 获取模型类型
        List<ModelType> modelTypes = modelTypeService.listByIds(typeIdList);
        Map<Long, ModelType> modelTypeMap = CollUtils.listToMap(modelTypes, ModelType::getId);

        List<Long> platformTypeIdList = CollUtils.mapToList(platTypeList, PlatType::getId);
        List<Long> model3DIdList = CollUtils.mapToList(platTypeList, PlatType::getModel3d);
        Map<Long,String> resourceMap = resourceService.selectMapByIdList(model3DIdList);
        // 平台参数 Map
        Map<Long, List<PlatParam>> platformParamMap = platParamService.selectMapByPlatTypeId(platformTypeIdList);
        Map<Long,List<PlatformComponentInfoVO>> componentMap = platComponentService.selectMapByPlatTypeId(platformTypeIdList);
        // 获取内链数据
        Map<Long, List<PlatComponentInternalLink>> platfromComponentInternalLinkMap = platComponentInternalLinkService.selectMapByPlatTypeId(platformTypeIdList);
        return buildModelVO(platTypeList,modelList,modelParamMap,platformParamMap,modelTypeMap,componentMap,resourceMap,platfromComponentInternalLinkMap);
    }

    private ModelVO buildModelVO(List<PlatType> platTypeList,
                                 List<Model> modelList,
                                 Map<Long, List<ModelParam>> modelParamMap,
                                 Map<Long, List<PlatParam>> platformParamMap,
                                 Map<Long, ModelType> modelTypeMap,
                                 Map<Long, List<PlatformComponentInfoVO>> componentMap,
                                 Map<Long,String> resourceMap,
                                 Map<Long, List<PlatComponentInternalLink>> platfromComponentInternalLinkMap) {
        ModelVO modelVO = new ModelVO();
        List<ModelVO.PlatformType> platformTypeList = new ArrayList<>();
        List<ModelVO.PlatformTypeComponent> platformTypeComponentList = new ArrayList<>();
        modelVO.setPlatformTypeList(platformTypeList);
        modelVO.setComponentList(platformTypeComponentList);

        ModelVO.PlatformType platformType;
        ModelVO.PlatformTypeComponent component;
        for (PlatType platType : platTypeList) {
            platformType = new ModelVO.PlatformType();
            platformTypeList.add(platformType);
            platformType.setId(platType.getId());
            platformType.setName(platType.getName());
            if (resourceMap.containsKey(platType.getModel3d())) {
                platformType.setIcon(resourceMap.get(platType.getModel3d()));
            }
            platformType.setType("WSF_PLATFORM"); // 暂时写死
            platformType.setTemplate(platType.getTemplate());

            if (platformParamMap.containsKey(platType.getId())) {
                List<PlatParam> platParamList = platformParamMap.get(platType.getId());
                Map<String,String> params = new HashMap<>();
                for (PlatParam platParam : platParamList) {
                    setParams(params,platParam.getName(),platParam.getValue(),platParam.getUnit());
                }
                platformType.setParams(params);
            }

            if (!componentMap.containsKey(platType.getId())) {
                continue;
            }
            List<PlatComponentInternalLink> platComponentInternalLinks = platfromComponentInternalLinkMap.get(platformType.getId());
            Map<Long, List<PlatComponentInternalLink>> componentInternalLinkMap = CollUtils.groupBy(platComponentInternalLinks, PlatComponentInternalLink::getComponentId);
            List<PlatformComponentInfoVO> componentInfoVOList = componentMap.get(platType.getId());
            Map<Long, String> componentNameMap = CollUtils.listToMap(componentInfoVOList, PlatformComponentInfoVO::getId, PlatformComponentInfoVO::getName);
            List<ModelVO.PlatformTypeComponent> componentList = new ArrayList<>();
            platformType.setComponents(componentList);
            for (PlatformComponentInfoVO platformComponentInfoVO : componentInfoVOList) {
                component = new ModelVO.PlatformTypeComponent();
                componentList.add(component);
                component.setId(platformComponentInfoVO.getId());
                component.setName(platformComponentInfoVO.getName());
                component.setType(platformComponentInfoVO.getType());
                component.setTemplate(platformComponentInfoVO.getTemplate());
                component.setComponentType(platformComponentInfoVO.getModelTypeName());
                component.setCustomName(platformComponentInfoVO.getCustomName());

                if (componentInternalLinkMap.containsKey(component.getId())) {
                    List<PlatComponentInternalLink> componentInternalLinks = componentInternalLinkMap.get(component.getId());
                    List<Long> internalLink = CollUtils.mapToList(componentInternalLinks, PlatComponentInternalLink::getInternalLinkComponentId);
                    List<String> internalLinKComponentNameList = new ArrayList<>();
                    for (Long componentId : internalLink) {
                        if (componentNameMap.containsKey(componentId)) {
                            String componentName = componentNameMap.get(componentId);
                            internalLinKComponentNameList.add(componentName);
                        }
                    }
                    component.setInternalLinkComponentName(internalLinKComponentNameList);
                }

                List<PlatComponentParam> platComponentParamList = platformComponentInfoVO.getPlatComponentParamList();
                if (CollUtils.isEmpty(platComponentParamList)) {
                    continue;
                }
                Map<String,String> params = new HashMap<>();
                for (PlatComponentParam platComponentParam : platComponentParamList) {
                    setParams(params,platComponentParam.getName(),platComponentParam.getValue(),platComponentParam.getUnit());
                }
                component.setParams(params);
            }
        }

        for (Model model : modelList) {
            component = new ModelVO.PlatformTypeComponent();
            platformTypeComponentList.add(component);
            component.setId(model.getId());
            component.setName(model.getName());
            component.setType(model.getType());
            component.setTemplate(model.getTemplate());

            if (modelTypeMap.containsKey(model.getTypeId())) {
                ModelType modelType = modelTypeMap.get(model.getTypeId());
                component.setComponentType(modelType.getName());
            }
            if (!modelParamMap.containsKey(model.getId())) {
                continue;
            }
            List<ModelParam> modelParamList = modelParamMap.get(model.getId());
            Map<String,String> params = new HashMap<>();
            component.setParams(params);
            for (ModelParam modelParam : modelParamList) {
                setParams(params,modelParam.getName(),modelParam.getValue(),modelParam.getUnit());
            }
        }
        return modelVO;
    }

    private void setParams(Map<String,String> params,String paramName,String value,String unit) {
        if (StrUtils.isBlank(value)) {
            return;
        }
        if (StrUtils.isNotBlank(unit)) {
            value = value + " " + unit;
        }
        params.put(paramName,value);
    }
}
