package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2024/3/22 16:01
 */
@ApiModel("下载天线接口输入参数")
public class RequestMsgAntDown {

	@ApiModelProperty("url数组")
	private List<String> downloadUrl;

	public List<String> getDownloadUrl() {
		return downloadUrl;
	}

	public void setDownloadUrl(List<String> downloadUrl) {
		this.downloadUrl = downloadUrl;
	}
}
