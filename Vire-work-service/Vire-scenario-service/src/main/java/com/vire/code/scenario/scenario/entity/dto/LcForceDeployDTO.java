package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

@Data
public class LcForceDeployDTO {

    private Long forceId;

    private String scenarioId;

    private Integer number;

    public Long getForceId() {
        return forceId;
    }

    public void setForceId(Long forceId) {
        this.forceId = forceId;
    }

    public String getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(String scenarioId) {
        this.scenarioId = scenarioId;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }
}
