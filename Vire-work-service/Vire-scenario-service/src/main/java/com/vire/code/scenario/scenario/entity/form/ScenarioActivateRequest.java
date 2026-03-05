package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioActivateRequest {

    @ApiModelProperty(value = "激活码")
    private String activationCode;

}
