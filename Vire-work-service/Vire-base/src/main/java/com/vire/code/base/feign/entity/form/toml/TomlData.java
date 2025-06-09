package com.vire.code.base.feign.entity.form.toml;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author vire
 * @date 2022/7/15 20:04
 */
public class TomlData {
    /**
     * 频率
     */
    @ApiModelProperty(value = "频率")
    private Double feq;

    /**
     * 发射平台
     */
    @ApiModelProperty(value = "发射平台")
    private Plat srcPlat;

    /**
     * 接收平台
     */
    @ApiModelProperty(value = "接收平台")
    private Plat dstPlat;

    public Double getFeq() {
        return feq;
    }

    public void setFeq(Double feq) {
        this.feq = feq;
    }

    public Plat getSrcPlat() {
        return srcPlat;
    }

    public void setSrcPlat(Plat srcPlat) {
        this.srcPlat = srcPlat;
    }

    public Plat getDstPlat() {
        return dstPlat;
    }

    public void setDstPlat(Plat dstPlat) {
        this.dstPlat = dstPlat;
    }
}
