package com.vire.code.scenario.core.entity.form.scenario.force;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ScenarioForceCompositionSearchForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "搜索条件")
    private String searchKey;
}
