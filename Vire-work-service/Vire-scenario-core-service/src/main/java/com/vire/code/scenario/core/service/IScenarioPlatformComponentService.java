package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.vo.scenario.platform.PlatformComponentInfoVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 想定平台组件服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-18 10:37:25
 */
public interface IScenarioPlatformComponentService extends IService<ScenarioPlatformComponent> {

    /**
     * 添加平台组件
     * @param para 数据
     */
    void addPlatformComponent(PlatformComponentAddForm para);

    /**
     * 根据想定 ID 查询所有组件
     * @param scenarioId 想定 ID
     * @return
     */
    Map<Long, List<ScenarioPlatformComponent>> selectMapByScenarioId(Long scenarioId);

    /**
     * 根据组件名称和平台 ID 获取平台组件
     * @param componentName 组件名称
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @return
     */
    ScenarioPlatformComponent getByPlatformComponentNameAndPlatformIdAndScenarioId(String componentName, Long platformId, Long scenarioId);

    /**
     * 编辑平台组件
     * @param platformComponentEditForm 数据
     */
    void editPlatformComponent(PlatformComponentEditForm platformComponentEditForm);

    /**
     * 查询平台组件信息以及其他
     * @param platformComponentSearchForm 查询数据
     * @return
     */
    PlatformComponentInfoVO selectPlatformComponentList(PlatformComponentSearchForm platformComponentSearchForm);
}