package com.vire.code.scenario.scenario.entity.form;

/**
 * @author liaojc
 * @date 2024/8/28 18:55
 */
public class RecentAccessAddReq {
    private Long userId;
    private Long scenarioId;

    private Integer isCase;

    public Integer getIsCase() {
        return isCase;
    }

    public RecentAccessAddReq setIsCase(Integer isCase) {
        this.isCase = isCase;
        return this;
    }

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
