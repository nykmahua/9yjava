package com.vire.code.base.feign.entity.form.trans;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 配置信息
 *
 * @author vire
 * @date 2022/8/30 17:40
 */
public class ParameterConfiguration {
    /**
     * 频率数量
     */
    @JsonProperty("_number")
    private Integer number;
    /**
     * 频率带宽
     */
    @JsonProperty("_band")
    private Double band;

    /**
     * 上下限频率
     */
    @JsonProperty("_range")
    private FrequencyRange range;

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public Double getBand() {
        return band;
    }

    public void setBand(Double band) {
        this.band = band;
    }

    public FrequencyRange getRange() {
        return range;
    }

    public void setRange(FrequencyRange range) {
        this.range = range;
    }
}
