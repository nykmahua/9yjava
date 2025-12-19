package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.convert.IScenarioPlatformComponentConvert;
import com.vire.code.scenario.scenario.entity.form.AddPlatOrTypeComponentPara;
import com.vire.code.scenario.scenario.entity.form.ScenarioPlatformComponentCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioPlatformComponentModifyRequest;
import com.vire.code.scenario.scenario.entity.model.ScenarioPlatformComponent;
import com.vire.code.scenario.scenario.entity.vo.ScenarioPlatformComponentVo;
import com.vire.code.scenario.scenario.mapper.ScenarioPlatformComponentMapper;
import com.vire.code.scenario.scenario.service.IScenarioPlatformComponentService;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.utils.CollUtils;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.script.ScriptBlockUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPlatformComponent(AddPlatOrTypeComponentPara para, Long platformId,ScenarioCacheUtil.OpenScenarioInfo openScenarioInfo) {
        validateExist(para,platformId,openScenarioInfo.getScenarioId());
        ScenarioPlatformComponent platformComponent = convertPlatformComponent(para,platformId,openScenarioInfo.getScenarioId());
        save(platformComponent);

        ScriptBlockUtils.writeScenarioPlatformComponent(platformComponent,para.getPlatName(),openScenarioInfo.getLocalPath());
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

    private ScenarioPlatformComponent convertPlatformComponent(AddPlatOrTypeComponentPara para, Long platformId, Long scenarioId) {
        AddPlatOrTypeComponentPara.Component component = para.getComponent();
        ScenarioPlatformComponent scenarioPlatformComponent = new ScenarioPlatformComponent();
        scenarioPlatformComponent.setComponentName(component.getComponentName());
        scenarioPlatformComponent.setComponentType(component.getComponentType());
        scenarioPlatformComponent.setComponentTypeName(component.getComponentTypeName());
        scenarioPlatformComponent.setPlatformId(platformId);
        scenarioPlatformComponent.setScenarioId(scenarioId);
        return scenarioPlatformComponent;
    }

    private void validateExist(AddPlatOrTypeComponentPara para, Long platformId,Long scenarioId) {
        if (ObjectUtil.isNull(para.getComponent())) {
            throw new ServiceException("添加组件数据为空");
        }
        AddPlatOrTypeComponentPara.Component component = para.getComponent();
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatformComponent.class)
                .eq(ScenarioPlatformComponent::getPlatformId, platformId)
                .eq(ScenarioPlatformComponent::getScenarioId, scenarioId)
                .eq(ScenarioPlatformComponent::getComponentName, component.getComponentName());
        if (count(queryWrapper) > 0) {
            throw new ServiceException("当前平台已存在该组件名称");
        }
    }

    private List<ScenarioPlatformComponent> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioPlatformComponent> queryWrapper = Wrappers.lambdaQuery(ScenarioPlatformComponent.class)
                .eq(ScenarioPlatformComponent::getScenarioId, scenarioId);
        return list(queryWrapper);
    }

}
