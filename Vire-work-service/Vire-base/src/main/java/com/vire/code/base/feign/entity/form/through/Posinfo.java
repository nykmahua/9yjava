package com.vire.code.base.feign.entity.form.through;

/**
 * 兵力位置
 *
 * @author vire
 * @date 2022/7/29 11:49
 */
public class Posinfo {

    /**
     * 经度
     */
    private double lon;
    /**
     * 纬度
     */
    private double lat;
    /**
     * 高度[m]
     */
    private double height;

    public double getLon() {
        return lon;
    }

    public void setLon(double lon) {
        this.lon = lon;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }
}
