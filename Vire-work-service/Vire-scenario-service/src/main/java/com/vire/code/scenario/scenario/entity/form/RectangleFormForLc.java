package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RectangleFormForLc extends ScenarioCalculationForm{

    /**
     * 矩形长轴
     */
    @ApiModelProperty("矩形长轴")
    private double rectangleLong;

    /**
     * 矩形短轴
     */
    @ApiModelProperty("矩形短轴")
    private double rectangle;

}
