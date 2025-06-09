package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2024/2/17 14:00
 */
@ApiModel("侦察计算输出参数")
public class ScoutOutputVO {
	@ApiModelProperty("计算结果，与输入辐射源信息一一对应")
	private List<ScoutOutputInfoVO> result;

	public List<ScoutOutputInfoVO> getResult() {
		return result;
	}

	public void setResult(List<ScoutOutputInfoVO> result) {
		this.result = result;
	}
}
