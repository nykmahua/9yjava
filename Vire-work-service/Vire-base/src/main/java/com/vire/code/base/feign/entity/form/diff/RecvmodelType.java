package com.vire.code.base.feign.entity.form.diff;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 接收平台类型
 *
 * @author vire
 * @date 2022/8/11 9:02
 */
public class RecvmodelType {

    /**
     * 平台类型
     */
    @JsonProperty("plat_type")
    private Integer platType;

    /**
     * 平台高度
     */
    @JsonProperty("dHeight")
    private Double height;

    public Integer getPlatType() {
        return platType;
    }

    public void setPlatType(Integer platType) {
        this.platType = platType;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }
}
