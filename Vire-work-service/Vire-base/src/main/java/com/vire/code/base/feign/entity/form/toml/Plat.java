package com.vire.code.base.feign.entity.form.toml;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author vire
 * @date 2022/7/15 20:03
 */
public class Plat {
    /**
     * 平台类型
     */
    @ApiModelProperty(value = "平台类型")
    private String strPlatType;
    /**
     * 经度
     */
    @ApiModelProperty(value = "经度")
    private Double lon;
    /**
     * 纬度
     */
    @ApiModelProperty(value = "维度")
    private Double lat;
    /**
     * 高度
     */
    @ApiModelProperty(value = "高度")
    private Double height;

    public String getStrPlatType() {
        return strPlatType;
    }

    public void setStrPlatType(String strPlatType) {
        this.strPlatType = strPlatType;
    }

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
