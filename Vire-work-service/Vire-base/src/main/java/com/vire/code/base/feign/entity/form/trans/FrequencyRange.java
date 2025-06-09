package com.vire.code.base.feign.entity.form.trans;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 频率 范围
 *
 * @author vire
 * @date 2022/8/30 17:43
 */
public class FrequencyRange {
    /**
     * 起始频率
     */
    @JsonProperty("_begin")
    private Double begin;
    /**
     * 终止频率
     */
    @JsonProperty("_end")
    private Double end;

    public Double getBegin() {
        return begin;
    }

    public void setBegin(Double begin) {
        this.begin = begin;
    }

    public Double getEnd() {
        return end;
    }

    public void setEnd(Double end) {
        this.end = end;
    }
}
