package com.vire.code.base.feign.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2024/2/17 14:05
 */
@ApiModel("侦察结果参考信息详情")
public class ScoutReferenceInfoVO {

	@ApiModelProperty("是否通视")
	private Boolean isVisibility;

	@ApiModelProperty("是否受到干扰")
	private Boolean isJam;

	@ApiModelProperty("自动匹配时使用的传播模型")
	private String useProp;

	@ApiModelProperty("传播模型损耗")
	private Double pathloss;

	public Boolean getIsVisibility() {
		return isVisibility;
	}

	public void setIsVisibility(Boolean visibility) {
		isVisibility = visibility;
	}

	public Boolean getIsJam() {
		return isJam;
	}

	public void setIsJam(Boolean jam) {
		isJam = jam;
	}

	public String getUseProp() {
		return useProp;
	}

	public void setUseProp(String useProp) {
		this.useProp = useProp;
	}

	public Double getPathloss() {
		return pathloss;
	}

	public void setPathloss(Double pathloss) {
		this.pathloss = pathloss;
	}
}
