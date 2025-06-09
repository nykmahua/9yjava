package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/1/3 17:28
 */
@ApiModel("平台结构体")
public class PlatPro {
	@ApiModelProperty("平台类型,Satellite:卫星=0;AirOrMiss:飞机或导弹=1;Car:车辆=2; Ship:舰船=3;Ground:地面设施=4,Other:其他类型=5;")
	private int plat_type;
	@ApiModelProperty("高度")
	private double dHeight;

	public int getPlat_type() {
		return plat_type;
	}

	public void setPlat_type(int plat_type) {
		this.plat_type = plat_type;
	}

	public double getdHeight() {
		return dHeight;
	}

	public void setdHeight(double dHeight) {
		this.dHeight = dHeight;
	}
}
