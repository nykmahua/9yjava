package com.vire.code.scenario.core.entity.form.scenario.scenario.group;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ScenarioGroupSearchForm {

    @ApiModelProperty(value = "是否案例库")
    @NotNull(message = "是否案例库")
    private Integer isCaseLibrary;
}
