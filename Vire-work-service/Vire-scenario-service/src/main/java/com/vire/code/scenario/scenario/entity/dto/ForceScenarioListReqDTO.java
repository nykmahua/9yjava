package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

@Data
public class ForceScenarioListReqDTO {

    private String scenarioId;

    private Long forceId;

    private String forceName;
}
