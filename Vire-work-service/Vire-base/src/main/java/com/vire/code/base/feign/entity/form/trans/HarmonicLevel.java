package com.vire.code.base.feign.entity.form.trans;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author vire
 * @date 2022/8/30 18:18
 */
public class HarmonicLevel {

    /**
     * 二次谐波电平
     */
    @JsonProperty("_quadratic")
    private Double quadratic;
    /**
     * 三次谐波电平
     */
    @JsonProperty("_cube")
    private Double cube;

    public Double getQuadratic() {
        return quadratic;
    }

    public void setQuadratic(Double quadratic) {
        this.quadratic = quadratic;
    }

    public Double getCube() {
        return cube;
    }

    public void setCube(Double cube) {
        this.cube = cube;
    }
}
