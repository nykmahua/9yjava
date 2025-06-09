package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/1/3 17:24
 */
@ApiModel("传播模型详细匹配请求参数")
public class RequestMsgALL {
	@ApiModelProperty("输入参数")
	private MatchAllInput input;

	public MatchAllInput getInput() {
		return input;
	}

	public void setInput(MatchAllInput input) {
		this.input = input;
	}
}
