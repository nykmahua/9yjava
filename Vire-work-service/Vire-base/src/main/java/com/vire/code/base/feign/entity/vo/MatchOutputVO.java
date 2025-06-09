package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2024/1/3 17:40
 */
@ApiModel("传播模型匹配返回结果")
public class MatchOutputVO {
	@ApiModelProperty("结果数组")
	private List<PropInfoVO> result;
	@ApiModelProperty("所有传播模型额外设置参数【自行解析】")
	private String propParamsJson;

	public List<PropInfoVO> getResult() {
		return result;
	}

	public void setResult(List<PropInfoVO> result) {
		this.result = result;
	}

	public String getPropParamsJson() {
		return propParamsJson;
	}

	public void setPropParamsJson(String propParamsJson) {
		this.propParamsJson = propParamsJson;
	}
}
