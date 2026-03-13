package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.base.entity.vo.ParameterVO;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.platform.*;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentParam;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentVO;
import com.vire.code.scenario.core.enums.ComponentTypeEnum;
import com.vire.code.scenario.core.enums.PlatformComponentClassificationEnum;
import com.vire.code.scenario.core.feign.vo.PlatformTypeInfoVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformComponentMapper;
import com.vire.code.scenario.core.service.*;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * <p>
 * 想定平台组件服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-18 10:37:25
 */
@Service
public class ScenarioPlatformComponentServiceImpl extends ServiceImpl<ScenarioPlatformComponentMapper, ScenarioPlatformComponent> implements IScenarioPlatformComponentService {

    @Resource
    private IScenarioPlatformComponentParamService scenarioPlatformComponentParamService;

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addPlatformComponent(ScenarioPlatformComponentAddForm para) {
        Long versionId = scenarioCache.getCurrentVersionId(para.getScenarioId());
        validateExist(para,para.getScenarioId());
        ScenarioPlatformComponent platformComponent = convertPlatformComponent(para);
        platformComponent.setVersionId(versionId);
        save(platformComponent);
        return platformComponent.getId();
    }

    @Override
    public Map<Long, List<ScenarioPlatformComponent>> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioPlatformComponent> platformComponentList = selectListByScenarioId(scenarioId);
        platformComponentList = CollUtils.filterToList(platformComponentList,item -> ObjectUtil.isNotNull(item.getPlatformId()));
        return CollUtils.groupBy(platformComponentList,ScenarioPlatformComponent::getPlatformId);
    }

    @Override
    public ScenarioPlatformComponent getByPlatformComponentNameAndPlatformIdAndScenarioId(String componentName, Long platformId, Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, CollUtils.convert(platformId), componentName,null);
        return getOne(queryWrapper);
    }

    @Override
    public void editPlatformComponent(ScenarioPlatformComponentEditForm platformComponentEditForm) {
        ScenarioPlatformComponent platformComponent = BeanUtil.toBean(platformComponentEditForm,ScenarioPlatformComponent.class);
        updateById(platformComponent);
    }

    @Override
    public ScenarioPlatformComponentInfoVO selectPlatformComponentList(ScenarioPlatformComponentParamSearchForm platformComponentSearchForm) {
        List<ScenarioPlatformComponent> platformComponents = selectListByScenarioIdAndPlatformId(platformComponentSearchForm.getScenarioId(), platformComponentSearchForm.getPlatformId());
        Map<Long, List<ScenarioPlatformComponentParamVO>> platformComponentParamMap = selectPlatformComponentParamMap(platformComponents, platformComponentSearchForm.getScenarioId(), platformComponentSearchForm.getPlatformId());
        return buildPlatformComponentInfoVO(platformComponents,platformComponentParamMap);
    }

    @Override
    public List<ScenarioPlatformComponent> selectPlatformComponentListByPlatformIdAndScenarioId(Long platformId, Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, CollUtils.convert(platformId), null, null);
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePlatformComponent(ScenarioPlatformComponentDeleteForm scenarioPlatformComponentDeleteForm) {
        removeById(scenarioPlatformComponentDeleteForm.getComponentId());
        // 删除属性值数据
        scenarioPlatformComponentParamService.delete(scenarioPlatformComponentDeleteForm.getScenarioId(),scenarioPlatformComponentDeleteForm.getPlatformId(),scenarioPlatformComponentDeleteForm.getComponentId());
    }

    private ScenarioPlatformComponentInfoVO buildPlatformComponentInfoVO(List<ScenarioPlatformComponent> platformComponents,Map<Long, List<ScenarioPlatformComponentParamVO>> platformComponentParamMap) {
        ScenarioPlatformComponentInfoVO platformComponentInfoVO = new ScenarioPlatformComponentInfoVO();
        if (CollUtils.isEmpty(platformComponents)) {
            return platformComponentInfoVO;
        }

        List<ScenarioPlatformComponentVO> platformComponentVOList = new ArrayList<>();
        platformComponentInfoVO.setPlatformComponents(platformComponentVOList);
        for (ScenarioPlatformComponent platformComponent : platformComponents) {
            ScenarioPlatformComponentVO componentVO = BeanUtil.toBean(platformComponent, ScenarioPlatformComponentVO.class);
            platformComponentVOList.add(componentVO);
            // 处理属性
            if (platformComponentParamMap.containsKey(platformComponent.getId())) {
                componentVO.setComponentParameters(platformComponentParamMap.get(platformComponent.getId()));
            }
        }
        return platformComponentInfoVO;
    }

    @Override
    public void validateExistMover(Long scenarioId, Long platformId) {
        if (ObjectUtil.isNull(platformId)) {
            return;
        }
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, CollUtils.convert(platformId), null, "推进器");
        if (count(queryWrapper) < 1) {
            throw new ServiceException("该平台不存在移动组件,请添加移动组件后再次尝试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long scenarioId, Long newScenarioId, Long versionId, Long platformId, Long newPlatformId) {
        List<ScenarioPlatformComponent> platformComponents = selectListByScenarioIdAndPlatformId(scenarioId, platformId);
        if (CollUtils.isEmpty(platformComponents)) {
            return;
        }
        Map<Long,List<ScenarioPlatformComponentParam>> componentParamMap = scenarioPlatformComponentParamService.selectMapByScenarioIdAndPlatformId(scenarioId,platformId);
        platformComponents.forEach(platformComponent -> {
            Long componentId = platformComponent.getId();
            platformComponent.reset();
            platformComponent.setScenarioId(newScenarioId);
            platformComponent.setPlatformId(newPlatformId);
            platformComponent.setVersionId(versionId);
            save(platformComponent);

            // 保存属性信息
            if (componentParamMap.containsKey(componentId)) {
                List<ScenarioPlatformComponentParam> componentParamList = componentParamMap.get(componentId);
                componentParamList.forEach(componentValue -> {
                    componentValue.reset();
                    componentValue.setComponentId(platformComponent.getId());
                    componentValue.setScenarioId(newScenarioId);
                    componentValue.setVersionId(versionId);
                    componentValue.setPlatformId(newPlatformId);
                });
                scenarioPlatformComponentParamService.saveBatch(componentParamList);
            }
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(List<PlatformTypeInfoVO.ComponentInfo> components,Long platformId,Long scenarioId,Long versionId) {
        if (CollUtils.isEmpty(components)) {
            return;
        }
        ScenarioPlatformComponent platformComponent;
        for (PlatformTypeInfoVO.ComponentInfo component : components) {
            platformComponent = new ScenarioPlatformComponent();
            platformComponent.setComponentName(ComponentTypeEnum.getComponentName(component.getModelTypeName(),component.getCustomName()));
            platformComponent.setComponentType(ComponentTypeEnum.getDestName(component.getModelTypeName()));
            platformComponent.setComponentTypeName(component.getType());
            platformComponent.setPlatformId(platformId);
            platformComponent.setScenarioId(scenarioId);
            platformComponent.setVersionId(versionId);
            platformComponent.setComponentOriginalName(component.getName());
            platformComponent.setIsPlatformTypeComponent(CommConstants.YES);

            save(platformComponent);

            List<ParameterVO> parameters = component.getParameters();
            scenarioPlatformComponentParamService.create(parameters,platformComponent.getId(),scenarioId,versionId,platformId);
        }
    }

    @Override
    public Map<Long, List<ScenarioPlatformComponentParamVO>> selectPlatformComponentParamMap(List<ScenarioPlatformComponent> platformComponentList, Long scenarioId, Long platformId) {
        List<Long> componentIdList = CollUtils.mapToList(platformComponentList, ScenarioPlatformComponent::getId);
        return scenarioPlatformComponentParamService.selectMapByScenarioIdAndPlatformIdAndComponentId(componentIdList,scenarioId,platformId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDefaultMover(List<Long> scenarioPlatformIdList,Long scenarioId,Long versionId) {
        if (CollUtils.isEmpty(scenarioPlatformIdList)) {
            return;
        }
        List<ScenarioPlatformComponent> componentList = new ArrayList<>();
        ScenarioPlatformComponent component;
        for (Long platformId : scenarioPlatformIdList) {
            component = new ScenarioPlatformComponent();
            component.setComponentName("air_01");
            component.setComponentType("推进器");
            component.setComponentTypeName("WSF_AIR_MOVER");
            component.setScenarioId(scenarioId);
            component.setVersionId(versionId);
            component.setPlatformId(platformId);
            componentList.add(component);
        }
        saveBatch(componentList);
    }

    @Override
    public Map<Long, List<ScenarioPlatformComponent>> selectMapOnlyCommByScenarioIdAndPlatformId(Long scenarioId, List<Long> platformIdList) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformIdList, null, ComponentTypeEnum.COMM.getSourceName());
        List<ScenarioPlatformComponent> platformComponents = list(queryWrapper);
        return CollUtils.groupBy(platformComponents,ScenarioPlatformComponent::getPlatformId);
    }

    @Override
    public List<ScenarioPlatformComponentVO> getPlatformComm(ScenarioPlatformComponentSearchForm platformComponentSearchForm) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(platformComponentSearchForm.getScenarioId(), Collections.singletonList(platformComponentSearchForm.getPlatformId()), null, null);
        List<ScenarioPlatformComponent> platformComponents = list(queryWrapper);
        return BeanUtil.copyToList(platformComponents, ScenarioPlatformComponentVO.class);
    }

    @Override
    public Map<Long, ScenarioPlatformComponent> selectMapByScenarioAndComponentId(Long scenarioId, Collection<Long> componentIdCollection) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, null, null, null);
        queryWrapper.in(ScenarioPlatformComponent::getId,componentIdCollection);
        List<ScenarioPlatformComponent> platformComponents = list(queryWrapper);
        return CollUtils.listToMap(platformComponents,ScenarioPlatformComponent::getId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePlatformComponent(boolean existMover,List<GenerateScenarioSaveRequest.PlatformComponentModel> platformComponentList, Map<String, ModelVO.PlatformTypeComponent> componentMap, Long platformId, Long scenarioId, Long versionId) {
        if (CollUtils.isEmpty(platformComponentList)) {
            return;
        }
        List<GenerateScenarioSaveRequest.PlatformComponentModel> modelList = CollUtils.filterToList(platformComponentList, item -> ComponentTypeEnum.MOVER.getDestName().equals(item.getComponentCategory()));
        if (CollUtils.isNotEmpty(modelList) && existMover) {
            throw new ServiceException("该平台类型已存在移动组件,不可添加移动组件");
        }
        List<ScenarioPlatformComponent> scenarioPlatformComponents = new ArrayList<>();
        for (GenerateScenarioSaveRequest.PlatformComponentModel platformComponentModel : platformComponentList) {
            if (!componentMap.containsKey(platformComponentModel.getComponentType())) {
                throw new ServiceException("模型库中不存在:" + platformComponentModel.getComponentType() + "该类型,请补充后再次尝试");
            }
            ModelVO.PlatformTypeComponent platformTypeComponent = componentMap.get(platformComponentModel.getComponentType());
            ScenarioPlatformComponent platformComponent = BeanUtil.toBean(platformComponentModel, ScenarioPlatformComponent.class);
            platformComponent.setComponentType(platformTypeComponent.getComponentType());
            platformComponent.setComponentTypeName(platformTypeComponent.getType());
            platformComponent.setPlatformId(platformId);
            platformComponent.setScenarioId(scenarioId);
            platformComponent.setVersionId(versionId);
            platformComponent.setComponentOriginalName(platformComponentModel.getComponentType());
            platformComponent.setIsPlatformTypeComponent(CommConstants.NO);
            scenarioPlatformComponents.add(platformComponent);
        }
        saveBatch(scenarioPlatformComponents);
    }

    @Override
    public Map<String, ScenarioPlatformComponent> selectMapByScenarioIdAndPlatformId(Long scenarioId, Long platformId) {
        List<ScenarioPlatformComponent> platformComponents = selectListByScenarioIdAndPlatformId(scenarioId, platformId);
        return CollUtils.listToMap(platformComponents,ScenarioPlatformComponent::getComponentName);
    }

    private ScenarioPlatformComponent convertPlatformComponent(ScenarioPlatformComponentAddForm para) {
        ScenarioPlatformComponentAddForm.Component component = para.getComponent();
        ScenarioPlatformComponent scenarioPlatformComponent = new ScenarioPlatformComponent();
        scenarioPlatformComponent.setComponentOriginalName(component.getComponentOriginalName());
        scenarioPlatformComponent.setComponentName(component.getComponentName());
        scenarioPlatformComponent.setComponentType(component.getComponentType());
        scenarioPlatformComponent.setComponentTypeName(component.getComponentTypeName());
        scenarioPlatformComponent.setPlatformId(para.getPlatformId());
        scenarioPlatformComponent.setScenarioId(para.getScenarioId());
        scenarioPlatformComponent.setIsPlatformTypeComponent(CommConstants.NO);
        return scenarioPlatformComponent;
    }

    private void validateExist(ScenarioPlatformComponentAddForm para, Long scenarioId) {
        if (ObjectUtil.isNull(para.getComponent())) {
            throw new ServiceException("添加组件数据为空");
        }
        ScenarioPlatformComponentAddForm.Component component = para.getComponent();
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, CollUtils.convert(para.getPlatformId()), component.getComponentName(),null);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("当前平台已存在该组件名称");
        }
        queryWrapper.eq(ScenarioPlatformComponent::getComponentType, PlatformComponentClassificationEnum.MOVEMENT.getComponentClassificationName());
        if (count(queryWrapper) > 0) {
            throw new ServiceException("当前平台已存在运动组件");
        }
    }

    private List<ScenarioPlatformComponent> selectListByScenarioId(Long scenarioId) {
        return selectListByScenarioIdAndPlatformId(scenarioId,null);
    }

    private List<ScenarioPlatformComponent> selectListByScenarioIdAndPlatformId(Long scenarioId,Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, CollUtils.convert(platformId),null,null);
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioPlatformComponent> buildLambdaQueryWrapper(Long scenarioId,List<Long> platformIdList,String componentName,String componentType) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioPlatformComponent.class)
                .eq(ScenarioPlatformComponent::getScenarioId, scenarioId)
                .eq(ScenarioPlatformComponent::getVersionId,versionId)
                .in(ObjectUtil.isNotNull(platformIdList),ScenarioPlatformComponent::getPlatformId,platformIdList)
                .eq(StrUtils.isNotBlank(componentName),ScenarioPlatformComponent::getComponentName,componentName)
                .eq(StrUtils.isNotBlank(componentType),ScenarioPlatformComponent::getComponentType,componentType);
    }
}
