package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class CombatStatusTransitionDiagramVO {

    @ApiModelProperty(value = "平台名称")
    private String name;

    @ApiModelProperty(value = "阵营")
    private String side;

    @ApiModelProperty("分类,海陆空天地")
    private String spatialDomain;

    @ApiModelProperty(value = "组件")
    private List<Component> children;


    @Data
    public static class Component {

        @ApiModelProperty(value = "组件名称")
        private String name;

    }
}
