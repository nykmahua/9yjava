package com.vire.code.scenario.calculate.entity.form.coverage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 平台位置 经度（度）纬度（度）高（米）
 *
 * @author vire
 * @date 2022/7/18 19:04
 */
@ApiModel("平台位置 经度（度）纬度（度）高（米）Form")
public class PosPointForm {
    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private double lon;
    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private double lat;
    /**
     * 高度[m]
     */
    @ApiModelProperty("高度[m]")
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
