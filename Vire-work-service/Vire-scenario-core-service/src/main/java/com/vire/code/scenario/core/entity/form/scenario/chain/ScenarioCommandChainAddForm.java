package com.vire.code.scenario.core.entity.form.scenario.chain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ScenarioCommandChainAddForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "指挥链名称")
    @NotBlank(message = "指挥链名称不能为空")
    private String commandChainName;

    @ApiModelProperty(value = "指挥官ID")
    @NotNull(message = "指挥官ID不能为空")
    private Long commander;
}
