package com.vire.code.base.feign.entity.form.recv;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vire.code.base.feign.entity.form.trans.AdvancedParameters;
import com.vire.code.base.feign.entity.form.trans.ParameterConfiguration;

/**
 * 获取接收机的频点信息 参数
 *
 * @author vire
 * @date 2022/8/31 9:49
 */
public class RecvFreqPoints {

    /**
     * 接收机灵敏度
     */
    @JsonProperty("_sensitivity")
    private Double sensitivity;
    /**
     * 噪声系数
     */
    @JsonProperty("_noiseFactor")
    private Double noiseFactor;
    /**
     * 噪声温度
     */
    @JsonProperty("_noiseTemperature")
    private Double noiseTemperature;
    /**
     * 配置信息
     */
    @JsonProperty("_config")
    private ParameterConfiguration config;
    /**
     * 高级参数
     */
    @JsonProperty("_advanced")
    private AdvancedParameters advanced;

    public Double getSensitivity() {
        return sensitivity;
    }

    public void setSensitivity(Double sensitivity) {
        this.sensitivity = sensitivity;
    }

    public Double getNoiseFactor() {
        return noiseFactor;
    }

    public void setNoiseFactor(Double noiseFactor) {
        this.noiseFactor = noiseFactor;
    }

    public Double getNoiseTemperature() {
        return noiseTemperature;
    }

    public void setNoiseTemperature(Double noiseTemperature) {
        this.noiseTemperature = noiseTemperature;
    }

    public ParameterConfiguration getConfig() {
        return config;
    }

    public void setConfig(ParameterConfiguration config) {
        this.config = config;
    }

    public AdvancedParameters getAdvanced() {
        return advanced;
    }

    public void setAdvanced(AdvancedParameters advanced) {
        this.advanced = advanced;
    }
}
