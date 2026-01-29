package com.vire.code.asset.center.room3d.bean;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 到单个输入点的距离信息
 */
@Data
public class DistanceToInput {

    private String inputPointName;
    @ApiModelProperty("坐标经度")
    private double longitude;
    @ApiModelProperty("坐标纬度")
    private double latitude;
    @ApiModelProperty("坐标海拔")
    private double altitude;
    @ApiModelProperty("水平距离(公里)")
    private double horizontalDistanceKm;
    @ApiModelProperty("垂直距离（米）")
    private double verticalDistanceM;
    @ApiModelProperty("计算三维直线距离")
    private double directDistanceM;

//    private TargetPoint targetPoint;
    // 构造器
    public DistanceToInput( String inputPointName,
                           double longitude, double latitude, double altitude,
                           double horizontalDistanceKm, double verticalDistanceM,
                           double directDistanceM) {
        this.inputPointName = inputPointName;
        this.longitude = longitude;
        this.latitude = latitude;
        this.altitude = altitude;
        this.horizontalDistanceKm = horizontalDistanceKm;
        this.verticalDistanceM = verticalDistanceM;
        this.directDistanceM = directDistanceM;
//        this.targetPoint = targetPoint;
    }



    @Override
    public String toString() {
        return String.format("到点%s的距离: 水平%.2fkm, 垂直%.1fm, 直线%.1fm",
                inputPointName, horizontalDistanceKm,
                verticalDistanceM, directDistanceM);
    }
}
