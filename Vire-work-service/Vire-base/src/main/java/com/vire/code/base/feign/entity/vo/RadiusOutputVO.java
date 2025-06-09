package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2023/11/8 11:13
 */
@ApiModel("最大通信范围计算输出")
public class RadiusOutputVO {
	/**
	 * 最大半径(Km)
	 */
	@ApiModelProperty("最大半径(Km)")
	private double maxRadius;
	/**
	 * 计算半径，当输入为多组时，该参数依次存放反推的半径，数组大小等于1时maxRadius值等于radius中元素值
	 */
	@ApiModelProperty("计算半径，当输入为多组时，该参数依次存放反推的半径，数组大小等于1时maxRadius值等于radius中元素值")
	private List<Double> radius;

	public double getMaxRadius() {
		return maxRadius;
	}

	public void setMaxRadius(double maxRadius) {
		this.maxRadius = maxRadius;
	}

	public List<Double> getRadius() {
		return radius;
	}

	public void setRadius(List<Double> radius) {
		this.radius = radius;
	}
}
