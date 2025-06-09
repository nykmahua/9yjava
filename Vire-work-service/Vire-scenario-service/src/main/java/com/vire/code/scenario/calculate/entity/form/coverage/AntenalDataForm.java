package com.vire.code.scenario.calculate.entity.form.coverage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/** （Azimuth(从0-360), Elevation(从0-180), Value(db值)）
 * @author vire
 * @date 2022/7/18 19:10
 */
@ApiModel("方向图的数据 Form")
public class AntenalDataForm {
    /**
     * 起始方位        Azimuth(从0-360)
     */
    @ApiModelProperty("起始方位        Azimuth(从0-360)")
    private Integer aziStart;
    /**
     * 终止方位
     */
    @ApiModelProperty("终止方位")
    private Integer aziEnd;
    /**
     * 起始俯仰
     */
    @ApiModelProperty("起始俯仰")
    private Integer eleStart;
    /**
     * 终止俯仰        Elevation(从0-180)
     */
    @ApiModelProperty("终止俯仰        Elevation(从0-180)")
    private Integer eleEnd;
    /**
     * 增益值         Value(db值)
     */
    @ApiModelProperty("增益值         Value(db值)")
    private Float gain;

    public Integer getAziStart() {
        return aziStart;
    }

    public void setAziStart(Integer aziStart) {
        this.aziStart = aziStart;
    }

    public Integer getAziEnd() {
        return aziEnd;
    }

    public void setAziEnd(Integer aziEnd) {
        this.aziEnd = aziEnd;
    }

    public Integer getEleStart() {
        return eleStart;
    }

    public void setEleStart(Integer eleStart) {
        this.eleStart = eleStart;
    }

    public Integer getEleEnd() {
        return eleEnd;
    }

    public void setEleEnd(Integer eleEnd) {
        this.eleEnd = eleEnd;
    }

    public Float getGain() {
        return gain;
    }

    public void setGain(Float gain) {
        this.gain = gain;
    }
}
