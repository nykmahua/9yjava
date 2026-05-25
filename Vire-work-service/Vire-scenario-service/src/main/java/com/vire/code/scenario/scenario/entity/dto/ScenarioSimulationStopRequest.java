package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ScenarioSimulationStopRequest {

    @ApiModelProperty(value = "想定编辑ID")
    @NotBlank(message = "想定编辑ID不能为空")
    private String scenarioEditId;
}
