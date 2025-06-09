package com.vire.code.base.feign.entity.form.trans;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 高级参数
 *
 * @author vire
 * @date 2022/8/30 17:47
 */
public class AdvancedParameters {

    /**
     * 设备类型：接收机：0，发射机：1
     */
    @JsonProperty("_type")
    private Integer type;

    /**
     * 3dB带宽
     */
    @JsonProperty("_BandWidth3dB")
    private Double bandWidth3dB;
    /**
     * 20dB带宽
     */
    @JsonProperty("_BandWidth20dB")
    private Double bandWidth20dB;
    /**
     * 40dB带宽
     */
    @JsonProperty("_BandWidth40dB")
    private Double bandWidth40dB;
    /**
     * 60dB带宽
     */
    @JsonProperty("_BandWidth60dB")
    private Double bandWidth60dB;
    /**
     * 采用自定义谐波电平
     */
    @JsonProperty("_harmonic")
    private Boolean harmonic;
    /**
     * 采用自定义杂散电平
     */
    @JsonProperty("_stray")
    private Boolean stray;
    /**
     * 谐波信息
     */
    @JsonProperty("_harmonicValue")
    private HarmonicLevel harmonicValue;
    /**
     * 杂散信息
     */
    @JsonProperty("_strayValues")
    private List<Double> strayValues;
    /**
     * 使用扩频
     */
    @JsonProperty("_SPSP")
    private Boolean spsp;
    /**
     * 使用跳频
     */
    @JsonProperty("_FrequencyHopping")
    private Boolean frequencyHopping;
    /**
     * 扩频信号带宽
     */
    @JsonProperty("_SPSPBandWidth")
    private Double sPSPBandWidth;
    /**
     * 基带信号带宽
     */
    @JsonProperty("_baseBandWidth")
    private Double baseBandWidth;
    /**
     * 跳频覆盖总带宽
     */
    @JsonProperty("_hoppingTotalBandWidth")
    private Double hoppingTotalBandWidth;
    /**
     * 跳频频点占用带宽
     */
    @JsonProperty("_hoppingOccupiedBandWidth")
    private Double hoppingOccupiedBandWidth;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Double getBandWidth3dB() {
        return bandWidth3dB;
    }

    public void setBandWidth3dB(Double bandWidth3dB) {
        this.bandWidth3dB = bandWidth3dB;
    }

    public Double getBandWidth20dB() {
        return bandWidth20dB;
    }

    public void setBandWidth20dB(Double bandWidth20dB) {
        this.bandWidth20dB = bandWidth20dB;
    }

    public Double getBandWidth40dB() {
        return bandWidth40dB;
    }

    public void setBandWidth40dB(Double bandWidth40dB) {
        this.bandWidth40dB = bandWidth40dB;
    }

    public Double getBandWidth60dB() {
        return bandWidth60dB;
    }

    public void setBandWidth60dB(Double bandWidth60dB) {
        this.bandWidth60dB = bandWidth60dB;
    }

    public Boolean getHarmonic() {
        return harmonic;
    }

    public void setHarmonic(Boolean harmonic) {
        this.harmonic = harmonic;
    }

    public Boolean getStray() {
        return stray;
    }

    public void setStray(Boolean stray) {
        this.stray = stray;
    }

    public HarmonicLevel getHarmonicValue() {
        return harmonicValue;
    }

    public void setHarmonicValue(HarmonicLevel harmonicValue) {
        this.harmonicValue = harmonicValue;
    }

    public List<Double> getStrayValues() {
        return strayValues;
    }

    public void setStrayValues(List<Double> strayValues) {
        this.strayValues = strayValues;
    }

    public Boolean getSpsp() {
        return spsp;
    }

    public void setSpsp(Boolean spsp) {
        this.spsp = spsp;
    }

    public Boolean getFrequencyHopping() {
        return frequencyHopping;
    }

    public void setFrequencyHopping(Boolean frequencyHopping) {
        this.frequencyHopping = frequencyHopping;
    }

    public Double getsPSPBandWidth() {
        return sPSPBandWidth;
    }

    public void setsPSPBandWidth(Double sPSPBandWidth) {
        this.sPSPBandWidth = sPSPBandWidth;
    }

    public Double getBaseBandWidth() {
        return baseBandWidth;
    }

    public void setBaseBandWidth(Double baseBandWidth) {
        this.baseBandWidth = baseBandWidth;
    }

    public Double getHoppingTotalBandWidth() {
        return hoppingTotalBandWidth;
    }

    public void setHoppingTotalBandWidth(Double hoppingTotalBandWidth) {
        this.hoppingTotalBandWidth = hoppingTotalBandWidth;
    }

    public Double getHoppingOccupiedBandWidth() {
        return hoppingOccupiedBandWidth;
    }

    public void setHoppingOccupiedBandWidth(Double hoppingOccupiedBandWidth) {
        this.hoppingOccupiedBandWidth = hoppingOccupiedBandWidth;
    }
}
