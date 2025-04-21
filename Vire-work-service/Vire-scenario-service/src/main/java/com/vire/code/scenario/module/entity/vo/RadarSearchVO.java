package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/5/8 14:45
 */
@ApiModel("雷达性能探测")
public class RadarSearchVO {
	@ApiModelProperty("水平覆盖hcd/垂直覆盖vcd）")
	private String name;

	@ApiModelProperty("数据")
	private Double[][] data;

	public RadarSearchVO() {
	}

	public RadarSearchVO(String name, Double[][] data) {
		this.name = name;
		this.data = data;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Double[][] getData() {
		return data;
	}

	public void setData(Double[][] data) {
		this.data = data;
	}
}
