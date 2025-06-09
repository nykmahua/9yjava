package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 *
 * @author wuql
 * @description:
 * @date 2023/11/8 11:11
 */
@ApiModel("通信范围计算参数")
public class RequestMsgRadiusInput {

	@ApiModelProperty("半径参数数组")
	 private List<RadiusInput> data;

	@ApiModelProperty("terrain地图下载地址")
	private String Url;

	@ApiModelProperty("取地图数据层数")
	private int level;


	@ApiModelProperty("下载地图认证信息，若没有该参数不赋值\t[若不使用terrain数据该参数不赋值]")
	private String authenticationstr;

	public List<RadiusInput> getData() {
		return data;
	}

	public void setData(List<RadiusInput> data) {
		this.data = data;
	}

	public String getUrl() {
		return Url;
	}

	public void setUrl(String url) {
		Url = url;
	}

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}

	public String getAuthenticationstr() {
		return authenticationstr;
	}

	public void setAuthenticationstr(String authenticationstr) {
		this.authenticationstr = authenticationstr;
	}
}
