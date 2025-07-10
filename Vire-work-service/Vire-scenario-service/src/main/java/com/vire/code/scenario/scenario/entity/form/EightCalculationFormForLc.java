package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EightCalculationFormForLc extends ScenarioCalculationForm {

//    /**
//     * 直道长度
//     */
//    @ApiModelProperty("直道长度")
//    private double ellipseLong;
//
//    /**
//     * 弯道半径
//     */
//    @ApiModelProperty("弯道半径")
//    private double ellipseShort;

    /**
     * 8字形直道长度
     */
    @ApiModelProperty("8字形直道长度")
    private double eightLong;

    /**
     * 弯道半径
     */
    @ApiModelProperty("弯道半径")
    private double radius;

    @ApiModelProperty("数量")
    private int size;
}
