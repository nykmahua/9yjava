package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2023/11/9 9:26
 */
@ApiModel("包络融合计算的输入参数")
public class VisibilityCalcByAngleInputs {

	@ApiModelProperty("包络计算输入")
	private List<VisibilityCalcByAngleInput> input;

	@ApiModelProperty("是否包络融合")
	private Boolean is_fusion;

	public List<VisibilityCalcByAngleInput> getInput() {
		return input;
	}

	public void setInput(List<VisibilityCalcByAngleInput> input) {
		this.input = input;
	}

	public Boolean getIs_fusion() {
		return is_fusion;
	}

	public void setIs_fusion(Boolean is_fusion) {
		this.is_fusion = is_fusion;
	}
}
