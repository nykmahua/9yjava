package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vire.code.scenario.common.utils.TreeNode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class TemplateParamVo implements TreeNode<Long, TemplateParamVo> {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String displayName;

    @ApiModelProperty("默认值")
    private String defaultValue;

    @ApiModelProperty("值类型")
    private String valueType;

    @ApiModelProperty("候选值")
    private List<String> candidateValues;

    @ApiModelProperty("单位类型ID")
    private Long unitTypeId;

    @ApiModelProperty("默认值单位")
    private String defaultValueUnit;

    @ApiModelProperty("候选单位")
    private List<String> candidateUnits;

    @ApiModelProperty("父ID")
    @JsonIgnore
    private Long parentId;

    @ApiModelProperty("子参数")
    private List<TemplateParamVo> children;

}