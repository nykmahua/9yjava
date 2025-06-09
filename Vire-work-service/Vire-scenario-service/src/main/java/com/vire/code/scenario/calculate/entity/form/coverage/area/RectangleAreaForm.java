package com.vire.code.scenario.calculate.entity.form.coverage.area;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 矩形区域
 *
 * @author vire
 * @date 2022/7/18 19:19
 */
@ApiModel("矩形区域Form")
public class RectangleAreaForm {

    /**
     * 起始经度 [°]
     */
    @ApiModelProperty("起始经度 [°]")
    private double start_lon;
    /**
     * 起始纬度 [°]
     */
    @ApiModelProperty("起始纬度 [°]")
    private double start_lat;
    /**
     * 终止经度 [°]
     */
    @ApiModelProperty("终止经度 [°]")
    private double end_lon;
    /**
     * 终止纬度 [°]
     */
    @ApiModelProperty("终止纬度 [°]")
    private double end_lat;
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
     * 高度类型,
     * Rela_sea=0;                    	//!< 相对海拔高度
     * Rela_ground=1;                    	//!< 相对地表高度
     */
    @ApiModelProperty("高度类型,\n" +
            "     Rela_sea=0 : 相对海拔高度\n" +
            "     Rela_ground=1 : 相对地表高度")
    private Integer altitude_type;
    /**
     * 采样高度 [m]
     */
    @ApiModelProperty("采样高度 [m]")
    private double altitude;

    public double getStart_lon() {
        return start_lon;
    }

    public void setStart_lon(double start_lon) {
        this.start_lon = start_lon;
    }

    public double getStart_lat() {
        return start_lat;
    }

    public void setStart_lat(double start_lat) {
        this.start_lat = start_lat;
    }

    public double getEnd_lon() {
        return end_lon;
    }

    public void setEnd_lon(double end_lon) {
        this.end_lon = end_lon;
    }

    public double getEnd_lat() {
        return end_lat;
    }

    public void setEnd_lat(double end_lat) {
        this.end_lat = end_lat;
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
}
