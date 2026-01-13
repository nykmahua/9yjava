package com.vire.code.scenario.core.entity.form.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ScenarioOpenForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "版本ID")
    @NotNull(message = "版本ID不能为空")
    private Long versionId;
}
