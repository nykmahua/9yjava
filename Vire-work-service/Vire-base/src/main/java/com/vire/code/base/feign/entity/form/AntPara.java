package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2024/2/17 13:46
 */
@ApiModel("天线参数-侦察")
public class AntPara {
	@ApiModelProperty("唯一标识天线名称")
	private String name;

	@ApiModelProperty("天线极化方式")
	private Integer antPol;

	@ApiModelProperty("天线架设高度")
	private Float antHeight;

	@ApiModelProperty("天线架设高度")
	private List<AntenalData> antDatamap;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getAntPol() {
		return antPol;
	}

	public void setAntPol(Integer antPol) {
		this.antPol = antPol;
	}

	public Float getAntHeight() {
		return antHeight;
	}

	public void setAntHeight(Float antHeight) {
		this.antHeight = antHeight;
	}

	public List<AntenalData> getAntDatamap() {
		return antDatamap;
	}

	public void setAntDatamap(List<AntenalData> antDatamap) {
		this.antDatamap = antDatamap;
	}
}
