package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EllipseCalculationForm extends ScenarioCalculationForm {

    /**
     * 矩形长轴
     */
    @ApiModelProperty("椭圆长轴")
    private double ellipseLong;

    /**
     * 矩形短轴
     */
    @ApiModelProperty("椭圆短轴")
    private double ellipseShort;

    private int size;
}
