package com.vire.code.scenario.calculate.entity.form.coverage.area;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 圆形区域
 *
 * @author vire
 * @date 2022/7/18 19:22
 */
@ApiModel("圆形区域Form")
public class CircleAreaForm {

    /**
     * 计算半径 [KM]
     */
    @ApiModelProperty("计算半径 [KM]")
    private double com_Raidus;
    /**
     * 径向间隔 [°]
     */
    @ApiModelProperty("径向间隔 [°]")
    private double lon_interval;
    /**
     * 纬向间隔 [°]
     */
    @ApiModelProperty("纬向间隔 [°]")
    private double lat_interval;
    /**
     * 高度类型
     * Rela_sea=0;                    	//!< 相对海拔高度
     * Rela_ground=1;                    	//!< 相对地表高度
     */
    @ApiModelProperty("高度类型\n" +
            "     Rela_sea=0 :  相对海拔高度\n" +
            "     * Rela_ground=1 ：  相对地表高度")
    private Integer altitude_type;
    /**
     * 采样高度[m]
     */
    @ApiModelProperty("采样高度[m]")
    private double altitude;

    /**
     * 计算区域中心经度 [°]
     */
    @ApiModelProperty("计算区域中心经度 [°]")
    double center_lon;
    /**
     * 计算区域中心纬度 [°]
     */
    @ApiModelProperty("计算区域中心纬度 [°]")
    double center_lat;

    public double getCom_Raidus() {
        return com_Raidus;
    }

    public void setCom_Raidus(double com_Raidus) {
        this.com_Raidus = com_Raidus;
    }

    public double getLon_interval() {
        return lon_interval;
    }

    public void setLon_interval(double lon_interval) {
        this.lon_interval = lon_interval;
    }

    public double getLat_interval() {
        return lat_interval;
    }

    public void setLat_interval(double lat_interval) {
        this.lat_interval = lat_interval;
    }

    public Integer getAltitude_type() {
        return altitude_type;
    }

    public void setAltitude_type(Integer altitude_type) {
        this.altitude_type = altitude_type;
    }

    public double getAltitude() {
        return altitude;
    }

    public void setAltitude(double altitude) {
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
