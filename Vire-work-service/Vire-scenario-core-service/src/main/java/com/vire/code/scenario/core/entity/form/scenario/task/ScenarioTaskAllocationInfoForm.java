package com.vire.code.scenario.core.entity.form.scenario.task;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioTaskAllocationInfoForm {

    @ApiModelProperty(value = "行为ID")
    private Long behaviorId;

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID")
    private Long platformId;
}
