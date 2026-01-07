package com.vire.code.scenario.core.entity.vo.scenario.force;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ScenarioForceCompositionVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "阵营")
    private String side;

    @ApiModelProperty(value = "类型;0:编组;1:装备")
    private String type;

    @ApiModelProperty(value = "是否基础设施;0:否;1:是")
    private String isInfrastructure;

    @ApiModelProperty(value = "父ID")
    private Long parentId;

    @ApiModelProperty(value = "本编组下平台数量")
    private Integer platformNum;

    @ApiModelProperty(value = "平台类型名称")
    private String platformTypeName;

    @ApiModelProperty(value = "分类名称")
    private String categoryName;

    @ApiModelProperty(value = "子节点")
    private List<ScenarioForceCompositionVO> children;
}
