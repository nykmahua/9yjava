package com.vire.code.base.feign.entity.vo.trans;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author vire
 * @date 2022/8/30 19:00
 */
@ApiModel("频点信息")
public class FrequencyPointVo {

    /**
     * 频点状态
     */
    @ApiModelProperty("频点状态")
    @JsonProperty("Type")
    private String type;
    /**
     * 基波
     */
    @ApiModelProperty("基波")
    @JsonProperty("Base")
    private SpectrumParameterVo base;
    /**
     * 谐波
     */
    @ApiModelProperty("谐波")
    @JsonProperty("Harmonic")
    private List<SpectrumParameterVo> harmonic;
    /**
     * 杂波
     */
    @ApiModelProperty("杂波")
    @JsonProperty("Stray")
    private List<SpectrumParameterVo> stray;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public SpectrumParameterVo getBase() {
        return base;
    }

    public void setBase(SpectrumParameterVo base) {
        this.base = base;
    }

    public List<SpectrumParameterVo> getHarmonic() {
        return harmonic;
    }

    public void setHarmonic(List<SpectrumParameterVo> harmonic) {
        this.harmonic = harmonic;
    }

    public List<SpectrumParameterVo> getStray() {
        return stray;
    }

    public void setStray(List<SpectrumParameterVo> stray) {
        this.stray = stray;
    }
}
