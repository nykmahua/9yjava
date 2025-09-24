package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vire.code.scenario.common.utils.TreeNode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
@ApiModel(value = "三维模型树节点")
public class Model3DCategoryNodeVo implements TreeNode<String, Model3DCategoryNodeVo> {
    @ApiModelProperty("分类名称")
    public String name;

    @JsonIgnore
    @ApiModelProperty("父级分类名称")
    private String parentName;

    @ApiModelProperty("子分类")
    private List<Model3DCategoryNodeVo> children;

    @ApiModelProperty("模型")
    private List<Model3DVo> models;

    @JsonIgnore
    @Override
    public String getId() {
        return name;
    }

    @JsonIgnore
    @Override
    public String getParentId() {
        return parentName;
    }

}
