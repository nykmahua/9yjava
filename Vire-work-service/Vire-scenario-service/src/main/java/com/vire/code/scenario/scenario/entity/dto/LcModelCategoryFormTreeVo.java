package com.vire.code.scenario.scenario.entity.dto;


import com.google.common.collect.Lists;
import com.vire.code.scenario.module.constant.ModelCategoryConstant;
import com.vire.code.utils.BaseUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;

/**
 * @author liaojc
 * @date 2024/3/22 16:55
 */
@Data
@ApiModel(value = "模型分类树节点")
public class LcModelCategoryFormTreeVo {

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

    /**
     * 在引擎内部实际使用的分类
     */
    private String path;

    private boolean canAdd;

    private Long forceId;

    private Integer platformNum;

    @ApiModelProperty(value = "可见性, 1可见, 0不可见")
    private Integer visibility;

    /**
     * 标签
     */
    @ApiModelProperty(value = "标签")
    private String label;

    private ArrayList<LcModelCategoryFormTreeVo> children;

    public boolean isCanAdd() {
        return canAdd;
    }

    public LcModelCategoryFormTreeVo setCanAdd(boolean canAdd) {
        this.canAdd = canAdd;
        return this;
    }

    public Integer getIsIntegration() {
        return isIntegration;
    }

    public LcModelCategoryFormTreeVo setIsIntegration(Integer isIntegration) {
        this.isIntegration = isIntegration;
        return this;
    }

    public Boolean getIsLastNode() {
        return isLastNode;
    }

    public LcModelCategoryFormTreeVo setIsLastNode(Boolean isLastNode) {
        this.isLastNode = isLastNode;
        return this;
    }

    public Boolean getLastNode() {
        return isLastNode;
    }

    public LcModelCategoryFormTreeVo setLastNode(Boolean lastNode) {
        isLastNode = lastNode;
        return this;
    }

    public LcModelCategoryFormTreeVo add(LcModelCategoryFormTreeVo child) {
        if (BaseUtils.isEmpty(child)) {
            this.children = Lists.newArrayList();
        }
        this.children.add(child);
        return this;
    }

    public LcModelCategoryFormTreeVo() {
    }

    public void addChild(LcModelCategoryFormTreeVo child) {
        if (CollectionUtils.isEmpty(children)) {
            children = new ArrayList<>();
        }
        children.add(child);
    }

    Comparator<LcModelCategoryFormTreeVo> comparator = (node1, node2) -> {
        // 比较
        String path1 = node1.getPath();
        String path2 = node2.getPath();
        if (StringUtils.isBlank(path1) && StringUtils.isBlank(path2)) {
            return 0;
        }
        if (StringUtils.isBlank(path1)) {
            return 1;
        }
        if (StringUtils.isBlank(path2)) {
            return -1;
        }

        String[] length1 = path1.split("\\.");
        String[] length2 = path2.split("\\.");
        if (length2.length == length1.length) {
            String name1 = length1[length1.length - 1];
            Integer num1 = ModelCategoryConstant.CATEGORY_SORT.get(name1);
            String name2 = length2[length2.length - 1];
            Integer num2 = ModelCategoryConstant.CATEGORY_SORT.get(name2);

            if (Objects.nonNull(num1) && Objects.nonNull(num2)) {
                return num1.compareTo(num2);
            }
            if (Objects.nonNull(num1)) {
                return -1;
            }
            if (Objects.nonNull(num2)) {
                return 1;
            }
            return name1.compareTo(name2);
        } else {
            return length1.length - length2.length;
        }
    };
}
