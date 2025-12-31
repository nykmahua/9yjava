package com.vire.code.scenario.core.entity.form.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioGeneralSearchForm {

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "查询条件")
    private String searchKey;
}
