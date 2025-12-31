package com.vire.code.scenario.core.entity.form.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ScenarioSaveAsForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "组ID")
    @NotNull(message = "组ID不能为空")
    private Long groupId;

    @ApiModelProperty(value = "想定名称")
    @NotBlank(message = "想定名称不能为空")
    private String scenarioName;
}
