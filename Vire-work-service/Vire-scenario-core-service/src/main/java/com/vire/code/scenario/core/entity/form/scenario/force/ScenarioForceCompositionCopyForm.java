package com.vire.code.scenario.core.entity.form.scenario.force;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ScenarioForceCompositionCopyForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;
}
