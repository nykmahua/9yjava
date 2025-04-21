package com.vire.code.scenario.scenario.entity.dto;

/**
 * @author liaojc
 * @date 2024/8/29 11:12
 */
public class ScenarioRecycleAddDto {

    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 场景ID
     */
    private Long scenarioId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
    }
}
