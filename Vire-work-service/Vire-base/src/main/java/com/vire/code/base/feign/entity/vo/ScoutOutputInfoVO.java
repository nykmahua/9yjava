package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/2/17 14:03
 */
@ApiModel("侦察计算结果输出参数详情")
public class ScoutOutputInfoVO {
	@ApiModelProperty("与目标之间的距离[Km]")
	private Double distance;

	@ApiModelProperty("是否探测到目标")
	private Boolean isScout;

	@ApiModelProperty("侦察结果参考信息")
	private ScoutReferenceInfoVO referenceInfo;

	public Double getDistance() {
		return distance;
	}

	public void setDistance(Double distance) {
		this.distance = distance;
	}

	public Boolean getIsScout() {
		return isScout;
	}

	public void setIsScout(Boolean scout) {
		isScout = scout;
	}

	public ScoutReferenceInfoVO getReferenceInfo() {
		return referenceInfo;
	}

	public void setReferenceInfo(ScoutReferenceInfoVO referenceInfo) {
		this.referenceInfo = referenceInfo;
	}
}
