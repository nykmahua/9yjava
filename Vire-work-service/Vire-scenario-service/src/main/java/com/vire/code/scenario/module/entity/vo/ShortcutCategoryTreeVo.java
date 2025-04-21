package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;

/**
 * @author liaojc
 * @date 2024/4/26 10:38
 */
@ApiModel(value = "ShortcutCategoryTreeVo")
public class ShortcutCategoryTreeVo {
    @ApiModelProperty("是否是快捷键")
    private boolean isShortcut;

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("父级id")
    private Long parentId;

    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("父级路径")
    private String parentPath;
    @ApiModelProperty("国别")
    private String state;


    @ApiModelProperty("阵营")
    private String side;

    @ApiModelProperty("是否是最后一个节点,true是,false否")
    private Boolean isLastNode;

    @ApiModelProperty("图标")
    private String icon;

    @ApiModelProperty("概述")
    private String described;

    @ApiModelProperty("创建时间")
    private String createdTime;


    @ApiModelProperty("创建者")
    private String createdBy;

    @ApiModelProperty("当前所处分类等级")
    private Long currentCategory;
    private ArrayList<ShortcutCategoryTreeVo> children;

    public boolean isShortcut() {
        return isShortcut;
    }

    public ShortcutCategoryTreeVo setShortcut(boolean shortcut) {
        isShortcut = shortcut;
        return this;
    }

    public Long getId() {
        return id;
    }

    public ShortcutCategoryTreeVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getParentId() {
        return parentId;
    }

    public ShortcutCategoryTreeVo setParentId(Long parentId) {
        this.parentId = parentId;
        return this;
    }

    public String getName() {
        return name;
    }

    public ShortcutCategoryTreeVo setName(String name) {
        this.name = name;
        return this;
    }

    public String getParentPath() {
        return parentPath;
    }

    public ShortcutCategoryTreeVo setParentPath(String parentPath) {
        this.parentPath = parentPath;
        return this;
    }

    public String getState() {
        return state;
    }

    public ShortcutCategoryTreeVo setState(String state) {
        this.state = state;
        return this;
    }

    public String getSide() {
        return side;
    }

    public ShortcutCategoryTreeVo setSide(String side) {
        this.side = side;
        return this;
    }

    public Boolean getLastNode() {
        return isLastNode;
    }

    public ShortcutCategoryTreeVo setLastNode(Boolean lastNode) {
        isLastNode = lastNode;
        return this;
    }

    public String getIcon() {
        return icon;
    }

    public ShortcutCategoryTreeVo setIcon(String icon) {
        this.icon = icon;
        return this;
    }

    public String getDescribed() {
        return described;
    }

    public ShortcutCategoryTreeVo setDescribed(String described) {
        this.described = described;
        return this;
    }

    public String getCreatedTime() {
        return createdTime;
    }

    public ShortcutCategoryTreeVo setCreatedTime(String createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public ShortcutCategoryTreeVo setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public Long getCurrentCategory() {
        return currentCategory;
    }

    public ShortcutCategoryTreeVo setCurrentCategory(Long currentCategory) {
        this.currentCategory = currentCategory;
        return this;
    }

    public ArrayList<ShortcutCategoryTreeVo> getChildren() {
        return children;
    }

    public ShortcutCategoryTreeVo setChildren(ArrayList<ShortcutCategoryTreeVo> children) {
        this.children = children;
        return this;
    }


}
