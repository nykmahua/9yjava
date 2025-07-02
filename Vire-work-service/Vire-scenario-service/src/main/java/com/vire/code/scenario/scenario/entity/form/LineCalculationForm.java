package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LineCalculationForm extends ScenarioCalculationForm {

    @ApiModelProperty("数量")
    private int size;

    /**
     * 距离
     */
    @ApiModelProperty("距离")
    private double distance;
}
