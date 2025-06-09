package com.vire.code.base.feign.entity.form.frequency.children.capital;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * "基波 谐波 杂波 参数
 *
 * @author tangfeihong
 * @date 2022/8/31 17:14
 */
public class SpectrumParameterCapital {

    /**
     * 频点值
     */
    @JsonProperty("Value")
    private Double value;
    /**
     * 电频
     */
    @JsonProperty("ElectricalLevel")
    private Double electricalLevel;
    /**
     * 同频道敏感度门限 dBm
     */
    @JsonProperty("SameChannelSensitivity")
    private Double sameChannelSensitivity;
    /**
     * 带外敏感度门限 dBm
     */
    @JsonProperty("OutBandSensitivity")
    private Double outBandSensitivity;

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public Double getElectricalLevel() {
        return electricalLevel;
    }

    public void setElectricalLevel(Double electricalLevel) {
        this.electricalLevel = electricalLevel;
    }

    public Double getSameChannelSensitivity() {
        return sameChannelSensitivity;
    }

    public void setSameChannelSensitivity(Double sameChannelSensitivity) {
        this.sameChannelSensitivity = sameChannelSensitivity;
    }

    public Double getOutBandSensitivity() {
        return outBandSensitivity;
    }

    public void setOutBandSensitivity(Double outBandSensitivity) {
        this.outBandSensitivity = outBandSensitivity;
    }
}
