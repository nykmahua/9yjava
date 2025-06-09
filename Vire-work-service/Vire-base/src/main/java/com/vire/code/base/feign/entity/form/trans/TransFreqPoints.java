package com.vire.code.base.feign.entity.form.trans;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;

/**
 * 发射机参数
 *
 * @author vire
 * @date 2022/8/30 17:36
 */
@ApiModel("发射机参数Form")
public class TransFreqPoints {

    /**
     * 发射机功率
     */
    @JsonProperty("_power")
    private Double power;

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

    public Double getPower() {
        return power;
    }

    public void setPower(Double power) {
        this.power = power;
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
