package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuql
 * @description:
 * @date 2023/11/9 9:26
 */
@ApiModel("侦察计算的输入参数")
public class RequestMsgScoutInput {

	@ApiModelProperty("侦察计算输入参数")
	private ScoutInput input;

	@ApiModelProperty("terrain地图下载地址")
	private String url;

	@ApiModelProperty("取地图数据层数")
	private Integer level;

	@ApiModelProperty("下载地图认证信息，若没有该参数不赋值")
	private String authenticationstr;

	public ScoutInput getInput() {
		return input;
	}

	public void setInput(ScoutInput input) {
		this.input = input;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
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
