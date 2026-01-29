package com.vire.code.asset.center.room3d.bean;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

// 1. 输入与输出数据结构 (与之前一致，但逻辑不同)
@Setter
@Getter
public class Point  {
    // Getter方法

    @ApiModelProperty("坐标点名称，必传，用于坐标名称记录")
    private String name;
    @ApiModelProperty("坐标经度")
    private double longitude;
    @ApiModelProperty("坐标纬度")
    private double latitude;
    @ApiModelProperty("坐标海拔")
    private Double altitude;

    public Point( String name, double longitude, double latitude, Double altitude) {
        this.name = name;
        this.longitude = longitude;
        this.latitude = latitude;
        this.altitude = altitude;
    }

    /**
     * 获取高度，如果为null则返回0
     */
    public double getAltitudeOrDefault() {
        return altitude != null ? altitude : 0.0;
    }

}