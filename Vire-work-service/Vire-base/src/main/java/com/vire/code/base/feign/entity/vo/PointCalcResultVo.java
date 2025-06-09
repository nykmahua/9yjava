package com.vire.code.base.feign.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * 覆盖结果
 *
 * @author vire
 * @date 2022/7/18 19:34
 */
public class PointCalcResultVo implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 采集点位置
	 */
	@JsonProperty("Pointpos")
	private PosPointVo pointpos;
	/**
	 * 当前点场强值 dBuV/m
	 */
	private Double value;

	/**
	 * 当前值是否有效
	 */
	@JsonProperty("is_UseValue")
	private Boolean useValue;

	public PosPointVo getPointpos() {
		return pointpos;
	}

	public void setPointpos(PosPointVo pointpos) {
		this.pointpos = pointpos;
	}

	public Double getValue() {
		return value;
	}

	public void setValue(Double value) {
		this.value = value;
	}

	public Boolean getUseValue() {
		return useValue;
	}

	public void setUseValue(Boolean useValue) {
		this.useValue = useValue;
	}
}
