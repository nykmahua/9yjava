package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2024/5/21 10:06
 */
@ApiModel("指挥链视图")
public class CommanderVo {
	@ApiModelProperty("指挥链树")
	private List<TreeNode> tree;

	@ApiModelProperty("未指定指挥官的平台列表")
	private List<PlatformVo> defaultList;

	public List<TreeNode> getTree() {
		return tree;
	}

	public void setTree(List<TreeNode> tree) {
		this.tree = tree;
	}

	public List<PlatformVo> getDefaultList() {
		return defaultList;
	}

	public void setDefaultList(List<PlatformVo> defaultList) {
		this.defaultList = defaultList;
	}
}
