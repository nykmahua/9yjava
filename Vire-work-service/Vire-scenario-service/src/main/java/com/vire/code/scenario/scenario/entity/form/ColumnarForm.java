package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * @author wuql
 * @description:
 * @date 2024/5/20 10:55
 */
@ApiModel("柱状体参数")
public class ColumnarForm implements Serializable {

	@ApiModelProperty("横轴")
	private Double xAxis;

	@ApiModelProperty("纵轴")
	private Double yAxis;

	@ApiModelProperty("最小半径")
	private String minRadius;

	@ApiModelProperty("最大半径")
	private String maxRadius;

	@ApiModelProperty("起始角度")
	private String startAngle;

	@ApiModelProperty("终止角度")
	private String endAngle;

	public Double getxAxis() {
		return xAxis;
	}

	public void setxAxis(Double xAxis) {
		this.xAxis = xAxis;
	}

	public Double getyAxis() {
		return yAxis;
	}

	public void setyAxis(Double yAxis) {
		this.yAxis = yAxis;
	}

	public String getMinRadius() {
		return minRadius;
	}

	public void setMinRadius(String minRadius) {
		this.minRadius = minRadius;
	}

	public String getMaxRadius() {
		return maxRadius;
	}

	public void setMaxRadius(String maxRadius) {
		this.maxRadius = maxRadius;
	}

	public String getStartAngle() {
		return startAngle;
	}

	public void setStartAngle(String startAngle) {
		this.startAngle = startAngle;
	}

	public String getEndAngle() {
		return endAngle;
	}

	public void setEndAngle(String endAngle) {
		this.endAngle = endAngle;
	}
}
