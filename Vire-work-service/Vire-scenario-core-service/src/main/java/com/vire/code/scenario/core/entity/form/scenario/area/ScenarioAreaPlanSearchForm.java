package com.vire.code.scenario.core.entity.form.scenario.area;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioAreaPlanSearchForm {

    @ApiModelProperty(value = "想定ID",required = true)
    private Long scenarioId;
}
