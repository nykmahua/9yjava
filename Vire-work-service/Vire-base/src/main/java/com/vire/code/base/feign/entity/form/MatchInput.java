package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/1/3 17:26
 */
@ApiModel("传播模型匹配请求参数实体")
public class MatchInput {
	@ApiModelProperty("发射平台类型")
	private PlatPro transmodelType;
	@ApiModelProperty("接收平台类型")
	private PlatPro recvsmodelType;

	public PlatPro getTransmodelType() {
		return transmodelType;
	}

	public void setTransmodelType(PlatPro transmodelType) {
		this.transmodelType = transmodelType;
	}

	public PlatPro getRecvsmodelType() {
		return recvsmodelType;
	}

	public void setRecvsmodelType(PlatPro recvsmodelType) {
		this.recvsmodelType = recvsmodelType;
	}
}
