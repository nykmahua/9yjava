package com.vire.code.scenario.module.entity.vo;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Lists;
import com.vire.code.utils.BaseUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;

/**
 * @author liaojc
 * @date 2024/3/22 16:55
 */
@Data
@ApiModel(value = "模型分类树节点")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ModelCategoryFormTreeVo {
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
    @ApiModelProperty("模型图片")
    private String image;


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

    @ApiModelProperty("当前分类表示的基类")
    private String type;

    private Integer isIntegration = 0;

    @ApiModelProperty("三维模型")
    private String model3d;

    /**
     * 在引擎内部实际使用的分类
     */
    private String path;

    private boolean canAdd;

    @ApiModelProperty(value = "可见性, 1可见, 0不可见")
    private Integer visibility;

    /**
     * 标签
     */
    @ApiModelProperty(value = "标签")
    private String label;

    private ArrayList<ModelCategoryFormTreeVo> children;

    public boolean isCanAdd() {
        return canAdd;
    }

    public ModelCategoryFormTreeVo setCanAdd(boolean canAdd) {
        this.canAdd = canAdd;
        return this;
    }

    public Integer getIsIntegration() {
        return isIntegration;
    }

    public ModelCategoryFormTreeVo setIsIntegration(Integer isIntegration) {
        this.isIntegration = isIntegration;
        return this;
    }

    public Boolean getIsLastNode() {
        return isLastNode;
    }

    public ModelCategoryFormTreeVo setIsLastNode(Boolean isLastNode) {
        this.isLastNode = isLastNode;
        return this;
    }

    public Boolean getLastNode() {
        return isLastNode;
    }

    public ModelCategoryFormTreeVo setLastNode(Boolean lastNode) {
        isLastNode = lastNode;
        return this;
    }

    public ModelCategoryFormTreeVo add(ModelCategoryFormTreeVo child) {
        if (BaseUtils.isEmpty(child)) {
            this.children = Lists.newArrayList();
        }
        this.children.add(child);
        return this;
    }

    public ModelCategoryFormTreeVo() {
    }

    public void addChild(ModelCategoryFormTreeVo child) {
        if (CollectionUtils.isEmpty(children)) {
            children = new ArrayList<>();
        }
        children.add(child);
    }
}
