package com.vire.code.scenario.calculate.entity.form.coverage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 辐射源参数
 *
 * @author vire
 * @date 2022/7/18 19:14
 */
@ApiModel("辐射源参数Form")
public class PlatActorForm {

    @ApiModelProperty("平台ID")
    private Long moduleId;
    /**
     * 对应的平台的类型
     */
    @ApiModelProperty(value = "对应的平台的类型")
    private String strPlatType;

    @ApiModelProperty("平台轨迹信息")
    private PosPointForm posPoint;
    /**
     * 发射功率 (W)
     */
    @ApiModelProperty("发射功率 (W)")
    private Double tranPower;
    /**
     * 天线参数
     */
    @ApiModelProperty("天线参数,暂时不需要")
    private AtnParaForm atnPara;
    /**
     * 工作频率  (MHz)
     */
    @ApiModelProperty("工作频率  (MHz)")
    private Double freqMHz;
    /**
     * 带宽 (MHz)
     */
    @ApiModelProperty("带宽 (MHz)")
    private Double bandWidth;

    /**
     * 兵力ID
     */
    @ApiModelProperty("兵力ID")
    private String actorID;

    /**
     * 模型ID
     * */
    @ApiModelProperty("模型ID")
    private Integer propType;

    /**
     * 兵力的调姿角度
     */
    @ApiModelProperty("兵力的调姿角度")
    private Altitude actorAdjustAngle;

    public Long getModuleId() {
        return moduleId;
    }

    public void setModuleId(Long moduleId) {
        this.moduleId = moduleId;
    }

    public String getStrPlatType() {
        return strPlatType;
    }

    public void setStrPlatType(String strPlatType) {
        this.strPlatType = strPlatType;
    }

    public PosPointForm getPosPoint() {
        return posPoint;
    }

    public void setPosPoint(PosPointForm posPoint) {
        this.posPoint = posPoint;
    }

    public Double getTranPower() {
        return tranPower;
    }

    public void setTranPower(Double tranPower) {
        this.tranPower = tranPower;
    }

    public AtnParaForm getAtnPara() {
        return atnPara;
    }

    public void setAtnPara(AtnParaForm atnPara) {
        this.atnPara = atnPara;
    }

    public Double getFreqMHz() {
        return freqMHz;
    }

    public void setFreqMHz(Double freqMHz) {
        this.freqMHz = freqMHz;
    }

    public Double getBandWidth() {
        return bandWidth;
    }

    public void setBandWidth(Double bandWidth) {
        this.bandWidth = bandWidth;
    }

    public String getActorID() {
        return actorID;
    }

    public void setActorID(String actorID) {
        this.actorID = actorID;
    }

    public Integer getPropType() {
        return propType;
    }

    public void setPropType(Integer propType) {
        this.propType = propType;
    }

    public Altitude getActorAdjustAngle() {
        return actorAdjustAngle;
    }

    public void setActorAdjustAngle(Altitude actorAdjustAngle) {
        this.actorAdjustAngle = actorAdjustAngle;
    }
}
