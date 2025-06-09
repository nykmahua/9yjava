package com.vire.code.scenario.calculate.entity.form.track;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author vire
 * @date 2022/7/16 16:55
 */
@ApiModel("原始轨迹信息及时间和速度Form")
public class OriginTrackPointForm {

    /**
     * 时间
     */
    @ApiModelProperty("时间")
    private Integer time;
    /**
     * 速度
     */
    @ApiModelProperty("速度")
    private Double speed;

    /**
     * 需要进行计算的轨迹点
     */
    @ApiModelProperty(value = "需要进行计算的轨迹点")
    private LatLongHeightForm latLongHeight;

    public Integer getTime() {
        return time;
    }

    public void setTime(Integer time) {
        this.time = time;
    }

    public Double getSpeed() {
        return speed;
    }

    public void setSpeed(Double speed) {
        this.speed = speed;
    }

    public LatLongHeightForm getLatLongHeight() {
        return latLongHeight;
    }

    public void setLatLongHeight(LatLongHeightForm latLongHeight) {
        this.latLongHeight = latLongHeight;
    }
}
