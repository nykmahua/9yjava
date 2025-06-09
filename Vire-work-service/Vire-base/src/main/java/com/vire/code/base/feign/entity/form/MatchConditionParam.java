package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/1/3 17:31
 */
@ApiModel("额外参数")
public class MatchConditionParam {
	@ApiModelProperty("当前辐射源与目标或者计算平台的距离")
	private double dDistance;
	@ApiModelProperty("是否是林区")
	private boolean is_forest;

	public double getdDistance() {
		return dDistance;
	}

	public void setdDistance(double dDistance) {
		this.dDistance = dDistance;
	}

	public boolean isIs_forest() {
		return is_forest;
	}

	public void setIs_forest(boolean is_forest) {
		this.is_forest = is_forest;
	}
}
