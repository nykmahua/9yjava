package com.vire.code.base.feign.entity.form.coverage;

/**
 * 辐射源参数
 *
 * @author vire
 * @date 2022/7/18 19:14
 */
public class PlatActor {

    /**
     * 兵力位置 经度（度）纬度（度）高（米）
     */
    private PosPoint actorPos;
    /**
     * 平台类型
     */
    private String strPlatType;
    /**
     * 发射功率 (W)
     */
    private Double tranPower;
    /**
     * 天线参数
     */
    private AtnPara atnParas;
    /**
     * 工作频率  (MHz)
     */
    private Double freqMHz;
    /**
     * 带宽 (MHz)
     */
    private Double bandWidth;

    /**
     * 兵力ID
     */
    private String actorID;

    /**
     * 兵力的调姿角度
     */
    private Altitude actorAdjustAngle;

    private Integer propType;

    private Integer propVisibility;

    private AtnAdjustAngle atnAdjustAngle;

    public PosPoint getActorPos() {
        return actorPos;
    }

    public void setActorPos(PosPoint actorPos) {
        this.actorPos = actorPos;
    }

    public String getStrPlatType() {
        return strPlatType;
    }

    public void setStrPlatType(String strPlatType) {
        this.strPlatType = strPlatType;
    }

    public Double getTranPower() {
        return tranPower;
    }

    public void setTranPower(Double tranPower) {
        this.tranPower = tranPower;
    }

    public AtnPara getAtnParas() {
        return atnParas;
    }

    public void setAtnParas(AtnPara atnParas) {
        this.atnParas = atnParas;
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

    public Altitude getActorAdjustAngle() {
        return actorAdjustAngle;
    }

    public void setActorAdjustAngle(Altitude actorAdjustAngle) {
        this.actorAdjustAngle = actorAdjustAngle;
    }

    public Integer getPropType() {
        return propType;
    }

    public void setPropType(Integer propType) {
        this.propType = propType;
    }

    public Integer getPropVisibility() {
        return propVisibility;
    }

    public void setPropVisibility(Integer propVisibility) {
        this.propVisibility = propVisibility;
    }

    public AtnAdjustAngle getAtnAdjustAngle() {
        return atnAdjustAngle;
    }

    public void setAtnAdjustAngle(AtnAdjustAngle atnAdjustAngle) {
        this.atnAdjustAngle = atnAdjustAngle;
    }
}
