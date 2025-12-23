package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentProperty;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentPropertyVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioPlatformComponentMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentPropertyService;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentService;
import com.vire.code.scenario.core.utils.CollUtils;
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
        return CollUtils.isEmpty(platformComponentList) ? Collections.emptyMap() : CollUtils.groupBy(platformComponentList,ScenarioPlatformComponent::getPlatformId);
    }

    @Override
    public ScenarioPlatformComponent getByPlatformComponentNameAndPlatformIdAndScenarioId(String componentName, Long platformId, Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatformComponent.class)
                .eq(ScenarioPlatformComponent::getComponentName, componentName)
                .eq(ScenarioPlatformComponent::getPlatformId, platformId)
                .eq(ScenarioPlatformComponent::getScenarioId, scenarioId);
        return getOne(queryWrapper);
    }

    @Override
    public void editPlatformComponent(ScenarioPlatformComponentEditForm platformComponentEditForm) {
        ScenarioPlatformComponent platformComponent = BeanUtil.toBean(platformComponentEditForm, ScenarioPlatformComponent.class);
        updateById(platformComponent);
    }

    @Override
    public ScenarioPlatformComponentInfoVO selectPlatformComponentList(ScenarioPlatformComponentSearchForm platformComponentSearchForm) {
        List<ScenarioPlatformComponent> platformComponents = selectListByScenarioIdAndPlatformId(platformComponentSearchForm.getScenarioId(), platformComponentSearchForm.getPlatformId());
        return buildPlatformComponentInfoVO(platformComponents);
    }

    @Override
    public List<ScenarioPlatformComponent> selectPlatformComponentListByPlatformIdAndScenarioId(Long platformId, Long scenarioId) {
        return Collections.emptyList();
    }

    private ScenarioPlatformComponentInfoVO buildPlatformComponentInfoVO(List<ScenarioPlatformComponent> platformComponents) {
        ScenarioPlatformComponentInfoVO platformComponentInfoVO = new ScenarioPlatformComponentInfoVO();
        if (CollUtils.isEmpty(platformComponents)) {
            return platformComponentInfoVO;
        }
        List<String> componentTypeList = CollUtils.map(platformComponents, ScenarioPlatformComponent::getComponentType, true);
        Map<String,List<ScenarioPlatformComponentProperty>> componentPropertyMap = platformComponentPropertyService.selectMapByComponentTypeList(componentTypeList);
        List<ScenarioPlatformComponentVO> platformComponentVOList = new ArrayList<>();
        platformComponentInfoVO.setPlatformComponents(platformComponentVOList);
        for (ScenarioPlatformComponent platformComponent : platformComponents) {
            ScenarioPlatformComponentVO componentVO = BeanUtil.toBean(platformComponent, ScenarioPlatformComponentVO.class);
            platformComponentVOList.add(componentVO);
            // 处理属性
            if (componentPropertyMap.containsKey(componentVO.getComponentType())) {
                List<ScenarioPlatformComponentProperty> componentPropertyList = componentPropertyMap.get(componentVO.getComponentType());
                List<ScenarioPlatformComponentPropertyVO> propertyVOS = BeanUtil.copyToList(componentPropertyList, ScenarioPlatformComponentPropertyVO.class);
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
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatformComponent.class)
                .eq(ScenarioPlatformComponent::getPlatformId, para.getPlatformId())
                .eq(ScenarioPlatformComponent::getScenarioId, scenarioId)
                .eq(ScenarioPlatformComponent::getComponentName, component.getComponentName());
        if (count(queryWrapper) > 0) {
            throw new ServiceException("当前平台已存在该组件名称");
        }
    }

    private List<ScenarioPlatformComponent> selectListByScenarioId(Long scenarioId) {
        return selectListByScenarioIdAndPlatformId(scenarioId,null);
    }

    private List<ScenarioPlatformComponent> selectListByScenarioIdAndPlatformId(Long scenarioId,Long platformId) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatformComponent.class)
                .eq(ScenarioPlatformComponent::getScenarioId, scenarioId);
        if (ObjectUtil.isNotNull(platformId)) {
            queryWrapper.eq(ScenarioPlatformComponent::getPlatformId,platformId);
        }
        return list(queryWrapper);
    }
}
