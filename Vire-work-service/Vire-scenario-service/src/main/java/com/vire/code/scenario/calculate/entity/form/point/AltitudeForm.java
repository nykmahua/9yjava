package com.vire.code.scenario.calculate.entity.form.point;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 姿态信息
 *
 * @author vire
 * @date 2022/8/29 11:39
 */
@ApiModel("姿态信息Form")
public class AltitudeForm {

    /**
     * !<方位角   °
     */
    @ApiModelProperty("方位角°")
    private Double x;
    /**
     * 俯仰角   °
     */
    @ApiModelProperty("俯仰角°")
    private Double y;
    /**
     * 滚转角   °
     */
    @ApiModelProperty("滚转角°")
    private Double z;

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getZ() {
        return z;
    }

    public void setZ(Double z) {
        this.z = z;
    }
}
