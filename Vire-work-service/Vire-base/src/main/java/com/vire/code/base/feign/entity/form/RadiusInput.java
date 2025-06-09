package com.vire.code.base.feign.entity.form;

import com.vire.code.base.feign.entity.form.coverage.Altitude;
import com.vire.code.base.feign.entity.form.coverage.AtnPara;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2023/11/8 11:05
 */
@ApiModel("反推半径参数")
public class RadiusInput {

	@ApiModelProperty("辐射源功率[W]")
	private double tranPower;

	@ApiModelProperty("辐射源天线增益[dB]")
	private double gain;

	@ApiModelProperty("其他增益[dB]")
	private double otherGain;

	@ApiModelProperty("接收门限[dB]")
	private double thresh;

	@ApiModelProperty("辐射源发射频率[MHz]")
	private double freqMhz;

	@ApiModelProperty("带宽[MHz]")
	private double bandwidth;

	@ApiModelProperty("其他衰减(若没有输入0)[dB]\t")
	private double otherAttenuation;

	@ApiModelProperty("辐射源位置信息 [°,°,m]")
	private PosPoint srcpointpos;

	@ApiModelProperty("干扰信息若不存在干扰该参数不输入")
	private List<JamInfo> jaminfos;

	@ApiModelProperty("最大返回半径[若该参数<=0 将不限制最大反推半径")
	private double maxRadius;
	@ApiModelProperty("天线信息")
	private AtnPara antInfo;

	@ApiModelProperty("平台的调姿角度")
	private Altitude platAdjustAngle;

	@ApiModelProperty("接收频率捷变组")
	private List<Double> freqAgilityArrayR;

	@ApiModelProperty("调制方式 [0~16]大于16按照16处理")
	private Integer waveType;

	@ApiModelProperty("是否跳频")
	private Boolean randomHopFreq;

	@ApiModelProperty("跳频有效干扰占比")
	private Double randomHopValidRatio;

	@ApiModelProperty("跳频速率")
	private Double freqInterval;

	@ApiModelProperty("0/跳频 1/直扩 2/跳扩")
	private Integer workMode;

	@ApiModelProperty("扩频码长度")
	private Integer codelength;

	@ApiModelProperty("背景噪声功率")
	private Double backgroundLoss;

	@ApiModelProperty("解调门限")
	private Double demodulation;

	@ApiModelProperty("参考计算高度")
	private Double calcHeight;

	@ApiModelProperty("角度间隔[度]")
	private Double angleInterval;

	@ApiModelProperty("步进[m]")
	private Double stepInterval;

	public double getTranPower() {
		return tranPower;
	}

	public void setTranPower(double tranPower) {
		this.tranPower = tranPower;
	}

	public double getGain() {
		return gain;
	}

	public void setGain(double gain) {
		this.gain = gain;
	}

	public double getOtherGain() {
		return otherGain;
	}

	public void setOtherGain(double otherGain) {
		this.otherGain = otherGain;
	}

	public double getThresh() {
		return thresh;
	}

	public void setThresh(double thresh) {
		this.thresh = thresh;
	}

	public double getFreqMhz() {
		return freqMhz;
	}

	public void setFreqMhz(double freqMhz) {
		this.freqMhz = freqMhz;
	}

	public double getBandwidth() {
		return bandwidth;
	}

	public void setBandwidth(double bandwidth) {
		this.bandwidth = bandwidth;
	}

	public double getOtherAttenuation() {
		return otherAttenuation;
	}

	public void setOtherAttenuation(double otherAttenuation) {
		this.otherAttenuation = otherAttenuation;
	}

	public PosPoint getSrcpointpos() {
		return srcpointpos;
	}

	public void setSrcpointpos(PosPoint srcpointpos) {
		this.srcpointpos = srcpointpos;
	}

	public List<JamInfo> getJaminfos() {
		return jaminfos;
	}

	public void setJaminfos(List<JamInfo> jaminfos) {
		this.jaminfos = jaminfos;
	}

	public double getMaxRadius() {
		return maxRadius;
	}

	public void setMaxRadius(double maxRadius) {
		this.maxRadius = maxRadius;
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

	public List<Double> getFreqAgilityArrayR() {
		return freqAgilityArrayR;
	}

	public void setFreqAgilityArrayR(List<Double> freqAgilityArrayR) {
		this.freqAgilityArrayR = freqAgilityArrayR;
	}

	public Integer getWaveType() {
		return waveType;
	}

	public void setWaveType(Integer waveType) {
		this.waveType = waveType;
	}

	public Boolean getRandomHopFreq() {
		return randomHopFreq;
	}

	public void setRandomHopFreq(Boolean randomHopFreq) {
		this.randomHopFreq = randomHopFreq;
	}

	public Double getRandomHopValidRatio() {
		return randomHopValidRatio;
	}

	public void setRandomHopValidRatio(Double randomHopValidRatio) {
		this.randomHopValidRatio = randomHopValidRatio;
	}

	public Double getFreqInterval() {
		return freqInterval;
	}

	public void setFreqInterval(Double freqInterval) {
		this.freqInterval = freqInterval;
	}

	public Integer getWorkMode() {
		return workMode;
	}

	public void setWorkMode(Integer workMode) {
		this.workMode = workMode;
	}

	public Integer getCodelength() {
		return codelength;
	}

	public void setCodelength(Integer codelength) {
		this.codelength = codelength;
	}

	public Double getBackgroundLoss() {
		return backgroundLoss;
	}

	public void setBackgroundLoss(Double backgroundLoss) {
		this.backgroundLoss = backgroundLoss;
	}

	public Double getDemodulation() {
		return demodulation;
	}

	public void setDemodulation(Double demodulation) {
		this.demodulation = demodulation;
	}

	public Double getCalcHeight() {
		return calcHeight;
	}

	public void setCalcHeight(Double calcHeight) {
		this.calcHeight = calcHeight;
	}

	public Double getAngleInterval() {
		return angleInterval;
	}

	public void setAngleInterval(Double angleInterval) {
		this.angleInterval = angleInterval;
	}

	public Double getStepInterval() {
		return stepInterval;
	}

	public void setStepInterval(Double stepInterval) {
		this.stepInterval = stepInterval;
	}
}
