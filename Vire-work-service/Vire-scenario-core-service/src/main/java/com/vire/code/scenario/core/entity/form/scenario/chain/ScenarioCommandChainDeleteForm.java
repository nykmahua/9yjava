package com.vire.code.scenario.core.entity.form.scenario.chain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ScenarioCommandChainDeleteForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "指挥链ID")
    @NotNull(message = "指挥链ID不能为空")
    private Long id;
}
