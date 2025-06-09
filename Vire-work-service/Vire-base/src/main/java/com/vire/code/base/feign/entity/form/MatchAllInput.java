package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/1/3 17:26
 */
@ApiModel("传播模型详细匹配请求参数实体")
public class MatchAllInput extends MatchInput{
	@ApiModelProperty("频率(Hz)")
	private double frequency;
	@ApiModelProperty("额外参数")
	private MatchConditionParam matchST;
	public double getFrequency() {
		return frequency;
	}

	public void setFrequency(double frequency) {
		this.frequency = frequency;
	}

	public MatchConditionParam getMatchST() {
		return matchST;
	}

	public void setMatchST(MatchConditionParam matchST) {
		this.matchST = matchST;
	}
}
