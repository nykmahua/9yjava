package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CombatResourceFlowVO {

    @ApiModelProperty(value = "阵营")
    private String side;

    private List<Tree> platforms;


    @Data
    public static class Tree {

        @ApiModelProperty(value = "名称")
        private String name;

        @ApiModelProperty(value = "子级")
        private List<Tree> children;
    }
}
