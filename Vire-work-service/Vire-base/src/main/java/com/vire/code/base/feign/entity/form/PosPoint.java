package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2023/11/8 10:58
 */
@ApiModel("位置信息")
public class PosPoint {

	@ApiModelProperty("经度")
	private double lon;

	@ApiModelProperty("纬度")
	private double lat;

	@ApiModelProperty("高度[m]")
	private double height;

	public double getLon() {
		return lon;
	}

	public void setLon(double lon) {
		this.lon = lon;
	}

	public double getLat() {
		return lat;
	}

	public void setLat(double lat) {
		this.lat = lat;
	}

	public double getHeight() {
		return height;
	}

	public void setHeight(double height) {
		this.height = height;
	}
}
