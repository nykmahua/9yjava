package com.vire.code.scenario.core.entity.form.scenario.task;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioTaskAllocationSearchForm {

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;
}
