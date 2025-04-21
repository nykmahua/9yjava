package com.vire.code.scenario.scenario.entity.vo;

import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2024/3/22 9:16
 */
public class TreeNode {

	/**
	 * 主键
	 */
	private Long id;

	/**
	 * 名称
	 */
	private String name;

	/**
	 * 父级编码
	 */
	private Long parentId;

	/**
	 * 子集合
	 */
	private List<TreeNode> children;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Long getParentId() {
		return parentId;
	}

	public void setParentId(Long parentId) {
		this.parentId = parentId;
	}

	public List<TreeNode> getChildren() {
		return children;
	}

	public void setChildren(List<TreeNode> children) {
		this.children = children;
	}

	public <T extends TreeNode> void add(T it) {
		this.children.add(it);
	}
}
