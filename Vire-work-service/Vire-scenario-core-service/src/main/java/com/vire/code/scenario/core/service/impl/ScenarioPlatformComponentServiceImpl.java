package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentProperty;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentValue;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentPropertyVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentVO;
import com.vire.code.scenario.core.enums.PlatformComponentClassificationEnum;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformComponentMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentPropertyService;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentService;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentValueService;
import com.vire.code.scenario.core.service.IScenarioService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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
    private IScenarioPlatformComponentPropertyService platformComponentPropertyService;

    @Resource
    private IScenarioPlatformComponentValueService scenarioPlatformComponentValueService;

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPlatformComponent(ScenarioPlatformComponentAddForm para) {
        validateExist(para,para.getScenarioId());
        ScenarioPlatformComponent platformComponent = convertPlatformComponent(para);
        save(platformComponent);
    }

    @Override
    public Map<Long, List<ScenarioPlatformComponent>> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioPlatformComponent> platformComponentList = selectListByScenarioId(scenarioId);
        return CollUtils.groupBy(platformComponentList,ScenarioPlatformComponent::getPlatformId);
    }

    @Override
    public ScenarioPlatformComponent getByPlatformComponentNameAndPlatformIdAndScenarioId(String componentName, Long platformId, Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId, componentName,null);
        return getOne(queryWrapper);
    }

    @Override
    public void editPlatformComponent(ScenarioPlatformComponentEditForm platformComponentEditForm) {
        ScenarioPlatformComponent platformComponent = BeanUtil.toBean(platformComponentEditForm,ScenarioPlatformComponent.class);
        updateById(platformComponent);
    }

    @Override
    public ScenarioPlatformComponentInfoVO selectPlatformComponentList(ScenarioPlatformComponentSearchForm platformComponentSearchForm) {
        List<ScenarioPlatformComponent> platformComponents = selectListByScenarioIdAndPlatformId(platformComponentSearchForm.getScenarioId(), platformComponentSearchForm.getPlatformId());
        // 组件类型列表
        List<String> componentTypeList = CollUtils.mapToList(platformComponents, ScenarioPlatformComponent::getComponentTypeName);
        Map<Long, List<ScenarioPlatformComponentValue>> platformComponentValueMap = scenarioPlatformComponentValueService.selectMapByScenarioIdAndVersionIdAndPlatformId(platformComponentSearchForm.getScenarioId(),platformComponentSearchForm.getPlatformId());
        return buildPlatformComponentInfoVO(platformComponents,componentTypeList,platformComponentValueMap);
    }

    @Override
    public List<ScenarioPlatformComponent> selectPlatformComponentListByPlatformIdAndScenarioId(Long platformId, Long scenarioId) {
        return Collections.emptyList();
    }

    @Override
    public void deletePlatformComponent(ScenarioPlatformComponentDeleteForm scenarioPlatformComponentDeleteForm) {
        removeById(scenarioPlatformComponentDeleteForm.getComponentId());
        // 删除属性值数据
        scenarioPlatformComponentValueService.remove(scenarioPlatformComponentDeleteForm.getScenarioId(),scenarioPlatformComponentDeleteForm.getPlatformId(),scenarioPlatformComponentDeleteForm.getComponentId());
    }

    private ScenarioPlatformComponentInfoVO buildPlatformComponentInfoVO(List<ScenarioPlatformComponent> platformComponents,List<String> componentTypeList,Map<Long, List<ScenarioPlatformComponentValue>> platformComponentValueMap) {
        ScenarioPlatformComponentInfoVO platformComponentInfoVO = new ScenarioPlatformComponentInfoVO();
        if (CollUtils.isEmpty(platformComponents)) {
            return platformComponentInfoVO;
        }

        Map<String,List<ScenarioPlatformComponentProperty>> componentPropertyMap = platformComponentPropertyService.selectMapByComponentTypeList(componentTypeList);

        List<ScenarioPlatformComponentVO> platformComponentVOList = new ArrayList<>();
        platformComponentInfoVO.setPlatformComponents(platformComponentVOList);
        for (ScenarioPlatformComponent platformComponent : platformComponents) {
            ScenarioPlatformComponentVO componentVO = BeanUtil.toBean(platformComponent, ScenarioPlatformComponentVO.class);
            platformComponentVOList.add(componentVO);
            // 处理属性
            if (componentPropertyMap.containsKey(componentVO.getComponentTypeName())) {
                List<ScenarioPlatformComponentValue> componentValueList = platformComponentValueMap.getOrDefault(platformComponent.getId(),new ArrayList<>());
                List<ScenarioPlatformComponentProperty> componentPropertyList = componentPropertyMap.get(componentVO.getComponentTypeName());
                List<ScenarioPlatformComponentPropertyVO> propertyVOS = platformComponentPropertyService.convertScenarioPlatformComponentPropertyVO(componentPropertyList,componentValueList);
                componentVO.setComponentParameters(propertyVOS);
            }
        }
        return platformComponentInfoVO;
    }

    private ScenarioPlatformComponent convertPlatformComponent(ScenarioPlatformComponentAddForm para) {
        ScenarioPlatformComponentAddForm.Component component = para.getComponent();
        ScenarioPlatformComponent scenarioPlatformComponent = new ScenarioPlatformComponent();
        scenarioPlatformComponent.setComponentName(component.getComponentName());
        scenarioPlatformComponent.setComponentType(component.getComponentType());
        scenarioPlatformComponent.setComponentTypeName(component.getComponentTypeName());
        scenarioPlatformComponent.setPlatformId(para.getPlatformId());
        scenarioPlatformComponent.setScenarioId(para.getScenarioId());
        return scenarioPlatformComponent;
    }

    private void validateExist(ScenarioPlatformComponentAddForm para, Long scenarioId) {
        if (ObjectUtil.isNull(para.getComponent())) {
            throw new ServiceException("添加组件数据为空");
        }
        ScenarioPlatformComponentAddForm.Component component = para.getComponent();
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, para.getPlatformId(), component.getComponentName(),null);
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
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId,null,null);
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioPlatformComponent> buildLambdaQueryWrapper(Long scenarioId,Long platformId,String componentName,String componentType) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioPlatformComponent.class)
                .eq(ScenarioPlatformComponent::getScenarioId, scenarioId)
                .eq(ScenarioPlatformComponent::getVersionId,versionId)
                .eq(ObjectUtil.isNotNull(platformId),ScenarioPlatformComponent::getPlatformId,platformId)
                .eq(StrUtils.isNotBlank(componentName),ScenarioPlatformComponent::getComponentName,componentName);
    }
}
