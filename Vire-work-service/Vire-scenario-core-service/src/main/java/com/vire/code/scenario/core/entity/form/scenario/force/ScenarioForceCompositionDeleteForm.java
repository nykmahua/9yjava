package com.vire.code.scenario.core.entity.form.scenario.force;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ScenarioForceCompositionDeleteForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "兵力编成ID")
    @NotNull(message = "兵力编成ID")
    private Long id;
}
