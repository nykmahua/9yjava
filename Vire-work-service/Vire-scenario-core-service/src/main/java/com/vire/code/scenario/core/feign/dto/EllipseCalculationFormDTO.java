package com.vire.code.scenario.core.feign.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EllipseCalculationFormDTO {

    /**
     * 原点经度
     */
    @ApiModelProperty("原点经度")
    private double longitude;

    /**
     * 原点经度
     */
    @ApiModelProperty("原点纬度")
    private double latitude;

    /**
     * 角度
     */
    @ApiModelProperty("角度")
    private double angle;

    /**
     * 直道长度
     */
    @ApiModelProperty("直道长度")
    private double ellipseLong;

    /**
     * 弯道半径
     */
    @ApiModelProperty("弯道半径")
    private double ellipseShort;

    private int size;

    /**
     * 半径
     */
    @ApiModelProperty("半径")
    private double radius;
}
