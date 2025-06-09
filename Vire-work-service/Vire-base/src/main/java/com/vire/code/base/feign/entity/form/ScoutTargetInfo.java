package com.vire.code.base.feign.entity.form;

import com.vire.code.base.feign.entity.form.coverage.Altitude;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/2/17 13:45
 */
public class ScoutTargetInfo {
	@ApiModelProperty("发射机位置")
	private PosPoint scoutPos;

	@ApiModelProperty("平台类型")
	private Integer strPlatType;

	@ApiModelProperty("天线参数")
	private AntPara antParas;

	@ApiModelProperty("工作频率(Mhz)")
	private Double freq;

	@ApiModelProperty("带宽(MHz)")
	private Double bandwidth;

	@ApiModelProperty("发射功率(W)")
	private Double power;

	@ApiModelProperty("指定使用的传播模型,可为空")
	private Integer useProp;

	@ApiModelProperty("平台的调姿角度")
	private Altitude platAdjustAngle;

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

	public AntPara getAntParas() {
		return antParas;
	}

	public void setAntParas(AntPara antParas) {
		this.antParas = antParas;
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

	public Double getPower() {
		return power;
	}

	public void setPower(Double power) {
		this.power = power;
	}

	public Integer getUseProp() {
		return useProp;
	}

	public void setUseProp(Integer useProp) {
		this.useProp = useProp;
	}
}
