package com.vire.code.scenario.calculate.entity.form.point;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 兵力位置 经度（度）纬度（度）高（米）
 *
 * @author vire
 * @date 2022/8/29 11:42
 */
@ApiModel("兵力位置Form")
public class PosPointForm {

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private Double lon;
    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private Double lat;
    /**
     * 高度[m]
     */
    @ApiModelProperty("高度[m]")
    private Double height;

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }
}
