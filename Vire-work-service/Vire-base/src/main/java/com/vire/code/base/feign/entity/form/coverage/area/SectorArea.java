package com.vire.code.base.feign.entity.form.coverage.area;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author vire
 * @date 2022/7/18 19:24
 */
public class SectorArea {

    /**
     * 计算最小半径 [KM]
     */
    private Double com_Min_R;
    /**
     * 计算最大半径 [KM]
     */
    private Double com_Max_R;
    /**
     * 平台方位角
     */
    @JsonProperty("Plat_angle")
    private Double platAngle;
    /**
     * 偏转角度 [°]
     */
    private Double angle;
    /**
     * 径向间隔 [°]
     */
    private Double lon_interval;
    /**
     * 纬向间隔 [°]
     */
    private Double lat_interval;
    /**
     * 高度类型
     * Rela_sea=0;                    	//!< 相对海拔高度
     * Rela_ground=1;                    	//!< 相对地表高度
     */
    private Integer altitude_type;
    /**
     * 采样高度[m]
     */
    private Double altitude;

    /**
     * 计算区域中心经度 [°]
     */
    private double center_lon;
    /**
     * 计算区域中心纬度 [°]
     */
    private double center_lat;

    public Double getCom_Min_R() {
        return com_Min_R;
    }

    public void setCom_Min_R(Double com_Min_R) {
        this.com_Min_R = com_Min_R;
    }

    public Double getCom_Max_R() {
        return com_Max_R;
    }

    public void setCom_Max_R(Double com_Max_R) {
        this.com_Max_R = com_Max_R;
    }

    public Double getPlatAngle() {
        return platAngle;
    }

    public void setPlatAngle(Double platAngle) {
        this.platAngle = platAngle;
    }

    public Double getAngle() {
        return angle;
    }

    public void setAngle(Double angle) {
        this.angle = angle;
    }

    public Double getLon_interval() {
        return lon_interval;
    }

    public void setLon_interval(Double lon_interval) {
        this.lon_interval = lon_interval;
    }

    public Double getLat_interval() {
        return lat_interval;
    }

    public void setLat_interval(Double lat_interval) {
        this.lat_interval = lat_interval;
    }

    public Integer getAltitude_type() {
        return altitude_type;
    }

    public void setAltitude_type(Integer altitude_type) {
        this.altitude_type = altitude_type;
    }

    public Double getAltitude() {
        return altitude;
    }

    public void setAltitude(Double altitude) {
        this.altitude = altitude;
    }

    public double getCenter_lon() {
        return center_lon;
    }

    public void setCenter_lon(double center_lon) {
        this.center_lon = center_lon;
    }

    public double getCenter_lat() {
        return center_lat;
    }

    public void setCenter_lat(double center_lat) {
        this.center_lat = center_lat;
    }
}
