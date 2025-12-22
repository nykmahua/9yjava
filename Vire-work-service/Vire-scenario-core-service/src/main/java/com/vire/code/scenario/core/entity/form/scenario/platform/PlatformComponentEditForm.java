package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlatformComponentEditForm {

    @ApiModelProperty(value = "组件ID")
    private Long id;

    /**
     * 方位角旋转最大值
     */
    @ApiModelProperty(value = "方位角旋转最大值")
    private BigDecimal azimuthalMaximum;

    /**
     * 方位角旋转最小值
     */
    @ApiModelProperty(value = "方位角旋转最小值")
    private BigDecimal azimuthalMinimum;

    /**
     * 俯仰角旋转最大值
     */
    @ApiModelProperty(value = "俯仰角旋转最大值")
    private BigDecimal anglePitchMaximum;

    /**
     * 俯仰角旋转最小值
     */
    @ApiModelProperty(value = "俯仰角旋转最小值")
    private BigDecimal anglePitchMinimum;

    /**
     * 开关
     */
    @ApiModelProperty(value = "开关")
    private String on;

    /**
     * 俯仰角
     */
    @ApiModelProperty(value = "俯仰角")
    private BigDecimal pitchAngle;

    /**
     * 滚转角
     */
    @ApiModelProperty(value = "滚转角")
    private BigDecimal rollAngle;

    @ApiModelProperty(value = "倾斜角")
    private BigDecimal inclinationAngle;

    /**
     * 偏航角
     */
    @ApiModelProperty(value = "偏航角")
    private BigDecimal yawAngle;
}
