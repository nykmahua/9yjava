package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.model.ScenarioBehavior;

/**
 * <p>
 * 想定行为树数据服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-22 16:49:20
 */
public interface IScenarioBehaviorService extends IService<ScenarioBehavior> {

    /**
     * 获取想定行为数据
     * @param scenarioId 想定 ID
     * @param platformName 平台名称
     * @param processName 行为名称
     * @return 想定行为
     */
    ScenarioBehavior getScenarioBehavior(Long scenarioId, String platformName, String processName);

    /**
     * 保存或修改想定行为
     * @param scenarioId 想定 ID
     * @param platformName 平台名称
     * @param processorName 行为名称
     * @param behaviorJSON 行为 JSON
     * @param startTime 开机时间
     * @param endTime 关机时间
     */
    void saveOrUpdateScenarioBehavior(Long scenarioId,String platformName, String processorName, String behaviorJSON, Long startTime,Long endTime);
}
