package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vire.code.scenario.common.utils.TreeNode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class PlatTypeTreeVo implements TreeNode<Long, PlatTypeTreeVo> {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("国家")
    private String state;

    @ApiModelProperty(value = "图标")
    private String icon;

    @ApiModelProperty(value = "阵营")
    private String side;

    @ApiModelProperty(value = "类型")
    private Type type;

    @ApiModelProperty("父级ID")
    @JsonIgnore
    private Long parentId;

    @ApiModelProperty("uniqueId")
    private String uniqueId;

    @ApiModelProperty
    private List<PlatTypeTreeVo> children;

    public enum Type {
        PLATFORM_TYPE,
        CATEGORY
    }

}