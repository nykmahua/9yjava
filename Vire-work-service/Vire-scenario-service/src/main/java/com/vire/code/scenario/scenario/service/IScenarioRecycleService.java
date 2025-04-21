package com.vire.code.scenario.scenario.service;

/**
 * @author liaojc
 * @date 2024/8/29 11:15
 */
public interface IScenarioRecycleService {

    /**
     * 从回收站恢复想定场景
     * @param userId
     * @param userId 操作人
     */
    void recover(Long scenarioId, Long userId);

    /**
     * 永久删除想定场景
     * @param userId
     * @param userId 操作人
     */
    void deletePermanently(Long scenarioId, Long userId);
}
