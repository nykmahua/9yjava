package com.vire.code.base.feign.entity.form.track;


/**
 * 需要进行计算的轨迹点
 *
 * @author vire
 * @date 2022/7/16 16:55
 */
public class OriginTrackPoint {

    /**
     * 时间
     */
    private Integer time;
    /**
     * 速度
     */
    private Double speed;

    /**
     * 需要进行计算的轨迹点
     */
    private LatLongHeight latLongHeight;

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

    public LatLongHeight getLatLongHeight() {
        return latLongHeight;
    }

    public void setLatLongHeight(LatLongHeight latLongHeight) {
        this.latLongHeight = latLongHeight;
    }
}
