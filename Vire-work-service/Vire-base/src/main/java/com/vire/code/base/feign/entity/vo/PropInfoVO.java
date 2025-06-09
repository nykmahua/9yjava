package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/1/4 10:42
 */
@ApiModel("匹配的传播模型结构")
public class PropInfoVO {
	@ApiModelProperty("传播模型索引值")
	private int propValue;
	@ApiModelProperty("传播模型名")
	private String propName;
	@ApiModelProperty("传播模型描述")
	private String propDescribe;

	public int getPropValue() {
		return propValue;
	}

	public void setPropValue(int propValue) {
		this.propValue = propValue;
	}

	public String getPropName() {
		return propName;
	}

	public void setPropName(String propName) {
		this.propName = propName;
	}

	public String getPropDescribe() {
		return propDescribe;
	}

	public void setPropDescribe(String propDescribe) {
		this.propDescribe = propDescribe;
	}
}
