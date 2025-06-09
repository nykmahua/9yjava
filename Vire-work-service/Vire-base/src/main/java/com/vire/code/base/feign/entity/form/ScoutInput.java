package com.vire.code.base.feign.entity.form;

import com.vire.code.base.feign.entity.form.coverage.Altitude;
import com.vire.code.base.feign.entity.form.coverage.AtnPara;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2024/2/17 13:39
 */
@ApiModel("侦察机信息")
public class ScoutInput {

	@ApiModelProperty("侦察机位置")
	private PosPoint scoutPos;

	@ApiModelProperty("平台类型")
	private Integer strPlatType;

	@ApiModelProperty("工作频率(Mhz)")
	private Double freq;

	@ApiModelProperty("带宽(MHz)")
	private Double bandwidth;

	@ApiModelProperty("灵敏度(dBW)")
	private Double sensitivity;

	@ApiModelProperty("参考计算高度层 如果该参数有值则发射机部署高度为该值")
	private Double calHeight;

	@ApiModelProperty("发射机信息")
	private List<ScoutTargetInfo> scoutTarget;

	@ApiModelProperty("干扰信息若不存在干扰该参数不输入")
	private List<JamInfo> jaminfos;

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

	public PosPoint getScoutPos() {
		return scoutPos;
	}

	public void setScoutPos(PosPoint scoutPos) {
		this.scoutPos = scoutPos;
	}

	public Integer getStrPlatType() {
		return strPlatType;
	}

	public void setStrPlatType(Integer strPlatType) {
		this.strPlatType = strPlatType;
	}

	public Double getFreq() {
		return freq;
	}

	public void setFreq(Double freq) {
		this.freq = freq;
	}

	public Double getBandwidth() {
		return bandwidth;
	}

	public void setBandwidth(Double bandwidth) {
		this.bandwidth = bandwidth;
	}

	public Double getSensitivity() {
		return sensitivity;
	}

	public void setSensitivity(Double sensitivity) {
		this.sensitivity = sensitivity;
	}

	public Double getCalHeight() {
		return calHeight;
	}

	public void setCalHeight(Double calHeight) {
		this.calHeight = calHeight;
	}

	public List<ScoutTargetInfo> getScoutTarget() {
		return scoutTarget;
	}

	public void setScoutTarget(List<ScoutTargetInfo> scoutTarget) {
		this.scoutTarget = scoutTarget;
	}

	public List<JamInfo> getJaminfos() {
		return jaminfos;
	}

	public void setJaminfos(List<JamInfo> jaminfos) {
		this.jaminfos = jaminfos;
	}
}
