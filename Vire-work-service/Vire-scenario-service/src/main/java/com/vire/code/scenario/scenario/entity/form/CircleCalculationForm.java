package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CircleCalculationForm extends ScenarioCalculationForm {

    /**
     * 半径
     */
    @ApiModelProperty("半径")
    private double radius;

    @ApiModelProperty("数量")
    private int size;
}
