package com.vire.code.base.feign.entity.vo.through;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 兵力位置
 *
 * @author vire
 * @date 2022/7/29 11:49
 */
@ApiModel("兵力所在位置 Form")
public class PosinfoVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 经度
	 */
	@ApiModelProperty("经度")
	private double lon;
	/**
	 * 纬度
	 */
	@ApiModelProperty("纬度")
	private double lat;
	/**
	 * 高度[m]
	 */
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
