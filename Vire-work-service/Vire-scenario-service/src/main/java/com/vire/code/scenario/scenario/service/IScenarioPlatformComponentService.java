package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.AddPlatOrTypeComponentPara;
import com.vire.code.scenario.scenario.entity.form.ScenarioPlatformComponentCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioPlatformComponentModifyRequest;
import com.vire.code.scenario.scenario.entity.model.ScenarioPlatformComponent;
import com.vire.code.scenario.scenario.entity.vo.ScenarioPlatformComponentVo;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;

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
     * @param platformId 平台ID
     * @param openScenarioInfo 想定缓存数据
     */
    void addPlatformComponent(AddPlatOrTypeComponentPara para, Long platformId,ScenarioCacheUtil.OpenScenarioInfo openScenarioInfo);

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
}