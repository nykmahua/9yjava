package com.vire.code.base.feign.entity.vo.link;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 平台经纬度
 *
 * @author vire
 * @date 2022/7/16 15:05
 */
@ApiModel("平台经纬度Vo")
public class PosVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 经度
	 */
	@ApiModelProperty("经度")
	private Double longitude;
	/**
	 * 纬度
	 */
	@ApiModelProperty("纬度")
	private Double latitude;
	/**
	 * 高度
	 */
	@ApiModelProperty("高度")
	private Double height;

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public Double getHeight() {
		return height;
	}

	public void setHeight(Double height) {
		this.height = height;
	}

}
