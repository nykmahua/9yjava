package com.vire.code.base.feign.entity.form;

import com.vire.code.base.feign.entity.form.coverage.Altitude;
import com.vire.code.base.feign.entity.form.coverage.AtnPara;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2023/11/8 11:03
 */
@ApiModel("干扰机信息参数")
public class JamInfo {

	@ApiModelProperty("干扰机位置")
	private PosPoint jampointpos;

	@ApiModelProperty("平台类型")
	private Integer strPlatType;

	@ApiModelProperty("干扰功率[w]")
	private double power;

	@ApiModelProperty("天线增益[dB]")
	private double antgain;

	@ApiModelProperty("频率[MHz]")
	private double freq;

	@ApiModelProperty("带宽[MHz]")
	private double bandwidth;

	@ApiModelProperty("天线信息")
	private AtnPara antInfo;

	@ApiModelProperty("平台的调姿角度")
	private Altitude platAdjustAngle;

	@ApiModelProperty("干扰信号类型ID（本项目共8类干扰信号）")
	private Integer jamSigID;

	@ApiModelProperty("干扰信号脉冲重复周期")
	private double PRT;

	@ApiModelProperty("干扰信号脉冲持续时间")
	private double pluseWidth;

	@ApiModelProperty("干扰信号中心频率（为多音干扰时，干扰中心频率并不唯一）")
	private List<Double> jamMultiMidFreq;

	@ApiModelProperty("干扰占空比")
	private double interferencedutyCycle;

	@ApiModelProperty("噪声调频系数")
	private double noiseFreqCoeff;

	@ApiModelProperty("噪声调幅增益")
	private double noiseAmCoeff;

	@ApiModelProperty("干扰信号中心带宽")
	private List<Double> jamMultiMidBandwidth;

	@ApiModelProperty("是否考虑等效天线")
	private boolean considerEquivalentAnt;

	public PosPoint getJampointpos() {
		return jampointpos;
	}

	public void setJampointpos(PosPoint jampointpos) {
		this.jampointpos = jampointpos;
	}

	public Integer getStrPlatType() {
		return strPlatType;
	}

	public void setStrPlatType(Integer strPlatType) {
		this.strPlatType = strPlatType;
	}

	public double getPower() {
		return power;
	}

	public void setPower(double power) {
		this.power = power;
	}

	public double getAntgain() {
		return antgain;
	}

	public void setAntgain(double antgain) {
		this.antgain = antgain;
	}

	public double getFreq() {
		return freq;
	}

	public void setFreq(double freq) {
		this.freq = freq;
	}

	public double getBandwidth() {
		return bandwidth;
	}

	public void setBandwidth(double bandwidth) {
		this.bandwidth = bandwidth;
	}

	public AtnPara getAntInfo() {
		return antInfo;
	}

	public void setAntInfo(AtnPara antInfo) {
		this.antInfo = antInfo;
	}

	public Altitude getPlatAdjustAngle() {
		return platAdjustAngle;
	}

	public void setPlatAdjustAngle(Altitude platAdjustAngle) {
		this.platAdjustAngle = platAdjustAngle;
	}

	public Integer getJamSigID() {
		return jamSigID;
	}

	public void setJamSigID(Integer jamSigID) {
		this.jamSigID = jamSigID;
	}

	public double getPRT() {
		return PRT;
	}

	public void setPRT(double PRT) {
		this.PRT = PRT;
	}

	public double getPluseWidth() {
		return pluseWidth;
	}

	public void setPluseWidth(double pluseWidth) {
		this.pluseWidth = pluseWidth;
	}

	public List<Double> getJamMultiMidFreq() {
		return jamMultiMidFreq;
	}

	public void setJamMultiMidFreq(List<Double> jamMultiMidFreq) {
		this.jamMultiMidFreq = jamMultiMidFreq;
	}

	public double getInterferencedutyCycle() {
		return interferencedutyCycle;
	}

	public void setInterferencedutyCycle(double interferencedutyCycle) {
		this.interferencedutyCycle = interferencedutyCycle;
	}

	public double getNoiseFreqCoeff() {
		return noiseFreqCoeff;
	}

	public void setNoiseFreqCoeff(double noiseFreqCoeff) {
		this.noiseFreqCoeff = noiseFreqCoeff;
	}

	public double getNoiseAmCoeff() {
		return noiseAmCoeff;
	}

	public void setNoiseAmCoeff(double noiseAmCoeff) {
		this.noiseAmCoeff = noiseAmCoeff;
	}

	public List<Double> getJamMultiMidBandwidth() {
		return jamMultiMidBandwidth;
	}

	public void setJamMultiMidBandwidth(List<Double> jamMultiMidBandwidth) {
		this.jamMultiMidBandwidth = jamMultiMidBandwidth;
	}

	public boolean isConsiderEquivalentAnt() {
		return considerEquivalentAnt;
	}

	public void setConsiderEquivalentAnt(boolean considerEquivalentAnt) {
		this.considerEquivalentAnt = considerEquivalentAnt;
	}
}
