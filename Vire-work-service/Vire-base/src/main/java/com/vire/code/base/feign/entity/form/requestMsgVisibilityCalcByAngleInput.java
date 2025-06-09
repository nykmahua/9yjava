package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2023/11/9 9:26
 */
@ApiModel("包络通视计算的输入参数")
public class requestMsgVisibilityCalcByAngleInput {

	@ApiModelProperty("包络通视计算输入参数")
	private VisibilityCalcByAngleInputs data;

	@ApiModelProperty("terrain地图下载地址")
	private String Url;

	@ApiModelProperty("取地图数据层数")
	private Integer level;

	@ApiModelProperty("下载地图认证信息，若没有该参数不赋值")
	private String authenticationstr;

	public VisibilityCalcByAngleInputs getData() {
		return data;
	}

	public void setData(VisibilityCalcByAngleInputs data) {
		this.data = data;
	}

	public String getUrl() {
		return Url;
	}

	public void setUrl(String url) {
		Url = url;
	}

	public Integer getLevel() {
		return level;
	}

	public void setLevel(Integer level) {
		this.level = level;
	}

	public String getAuthenticationstr() {
		return authenticationstr;
	}

	public void setAuthenticationstr(String authenticationstr) {
		this.authenticationstr = authenticationstr;
	}
}
