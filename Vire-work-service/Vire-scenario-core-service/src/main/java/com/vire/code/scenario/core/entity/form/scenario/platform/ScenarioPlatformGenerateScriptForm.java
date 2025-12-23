package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ScenarioPlatformGenerateScriptForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;
}
