package com.vire.code.base.feign.entity.form.frequency.children.capital;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 频点信息
 *
 * @author tangfeihong
 * @date 2022/8/31 17:12
 */
public class FrequencyPointCapital {

    /**
     * 频点状态
     */
    @JsonProperty("Type")
    private String type;
    /**
     * 基波
     */
    @JsonProperty("Base")
    private SpectrumParameterCapital base;
    /**
     * 谐波
     */
    @JsonProperty("Harmonic")
    private List<SpectrumParameterCapital> harmonic;
    /**
     * 杂波
     */
    @JsonProperty("Stray")
    private List<SpectrumParameterCapital> stray;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public SpectrumParameterCapital getBase() {
        return base;
    }

    public void setBase(SpectrumParameterCapital base) {
        this.base = base;
    }

    public List<SpectrumParameterCapital> getHarmonic() {
        return harmonic;
    }

    public void setHarmonic(List<SpectrumParameterCapital> harmonic) {
        this.harmonic = harmonic;
    }

    public List<SpectrumParameterCapital> getStray() {
        return stray;
    }

    public void setStray(List<SpectrumParameterCapital> stray) {
        this.stray = stray;
    }
}
