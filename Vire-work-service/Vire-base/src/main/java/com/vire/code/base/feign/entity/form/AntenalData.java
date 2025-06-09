package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/2/17 13:49
 */
@ApiModel("天线数据定义-侦察")
public class AntenalData {
	@ApiModelProperty("起始方位")
	private Integer aziStart;

	@ApiModelProperty("终止方位")
	private Integer aziEnd;

	@ApiModelProperty("起始俯仰")
	private Integer eleStart;

	@ApiModelProperty("终止俯仰")
	private Integer eleEnd;

	@ApiModelProperty("增益值")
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
