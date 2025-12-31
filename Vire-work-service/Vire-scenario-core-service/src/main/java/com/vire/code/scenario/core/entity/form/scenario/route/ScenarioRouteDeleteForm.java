package com.vire.code.scenario.core.entity.form.scenario.route;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ScenarioRouteDeleteForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "路径规划ID")
    @NotNull(message = "路径规划ID不能为空")
    private Long routePlanId;
}
