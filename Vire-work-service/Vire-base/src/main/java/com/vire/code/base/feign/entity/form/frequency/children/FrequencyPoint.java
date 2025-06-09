package com.vire.code.base.feign.entity.form.frequency.children;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 频点信息
 *
 * @author tangfeihong
 * @date 2022/8/31 17:12
 */
public class FrequencyPoint {

    /**
     * 频点状态
     */
    @JsonProperty("_type")
    private String type;
    /**
     * 基波
     */
    @JsonProperty("_base")
    private SpectrumParameter base;
    /**
     * 谐波
     */
    @JsonProperty("_harmonic")
    private List<SpectrumParameter> harmonic;
    /**
     * 杂波
     */
    @JsonProperty("_stray")
    private List<SpectrumParameter> stray;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public SpectrumParameter getBase() {
        return base;
    }

    public void setBase(SpectrumParameter base) {
        this.base = base;
    }

    public List<SpectrumParameter> getHarmonic() {
        return harmonic;
    }

    public void setHarmonic(List<SpectrumParameter> harmonic) {
        this.harmonic = harmonic;
    }

    public List<SpectrumParameter> getStray() {
        return stray;
    }

    public void setStray(List<SpectrumParameter> stray) {
        this.stray = stray;
    }
}
