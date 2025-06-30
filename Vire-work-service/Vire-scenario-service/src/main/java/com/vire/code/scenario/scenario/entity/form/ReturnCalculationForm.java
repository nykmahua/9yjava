package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ReturnCalculationForm extends ScenarioCalculationForm {

    /**
     * 半径
     */
    @ApiModelProperty("半径")
    private double radius;

    /**
     * 距离
     */
    @ApiModelProperty("距离")
    private double distance;

}
