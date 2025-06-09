package com.vire.code.base.feign.entity.vo.link;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * @author vire
 * @date 2022/7/16 15:45
 */
@ApiModel("链路计算结果Vo")
public class LinkCalcOutVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 采样时间
	 */
	@ApiModelProperty("采样时间")
	private String spltime;
	/**
	 * 路损
	 */
	@ApiModelProperty("路损")
	private double pathloss;
	/**
	 * 时延
	 */
	@ApiModelProperty("时延")
	private double delay;
	/**
	 * 信噪比
	 */
	@ApiModelProperty("信噪比")
	@JsonProperty("SNR")
	private double snr;
	/**
	 * 接收功率
	 */
	@ApiModelProperty("接收功率")
	private double recvPower;

	public String getSpltime() {
		return spltime;
	}

	public void setSpltime(String spltime) {
		this.spltime = spltime;
	}

	public double getPathloss() {
		return pathloss;
	}

	public void setPathloss(double pathloss) {
		this.pathloss = pathloss;
	}

	public double getDelay() {
		return delay;
	}

	public void setDelay(double delay) {
		this.delay = delay;
	}

	public double getSnr() {
		return snr;
	}

	public void setSnr(double snr) {
		this.snr = snr;
	}

	public double getRecvPower() {
		return recvPower;
	}

	public void setRecvPower(double recvPower) {
		this.recvPower = recvPower;
	}
}
