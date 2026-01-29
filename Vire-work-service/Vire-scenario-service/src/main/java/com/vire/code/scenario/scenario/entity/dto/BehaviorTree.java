package com.vire.code.scenario.scenario.entity.dto;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class BehaviorTree {
    @ApiModelProperty("行为树名称")
    private String behaviorTreeName;
    @ApiModelProperty(value = "开机时间")
    private String startTime;
    @ApiModelProperty(value = "关机时间")
    private String endTime;
    @ApiModelProperty("节点变量")
    private List<JSONObject> scriptVariable = new ArrayList<>();
//    private List<Param> scriptVariable = new ArrayList<>();

    @ApiModelProperty("节点列表")
    private List<BehaviorNode> behaviorTreeNode = new ArrayList<>();

    @ApiModelProperty(value = "方案类型")
    private int schemeType;

    @Data
    static public class BehaviorNode {
        @ApiModelProperty("节点id")
        @JsonProperty("id")
        private String id;
        @ApiModelProperty("父节点id")
        private String parentId;
        @ApiModelProperty("节点名称")
        private String name;
        @ApiModelProperty("节点中文名称，用于显示")
        private String chineseName;
        @ApiModelProperty("节点类型")
        private String type;
        @ApiModelProperty("节点描述")
        private String describe;
        @ApiModelProperty("属性")
        private List<String> attributes;
        @ApiModelProperty("节点变量")
        private List<JSONObject> scriptVariable = new ArrayList<>();
        //    private List<Param> scriptVariable = new ArrayList<>();

    }

//    @Data
//    static public class Param {
//        @ApiModelProperty("变量名称")
//        private String declaration;
//        @ApiModelProperty("变量值")
//        private String value;
//        @ApiModelProperty("变量类型")
//        private String type;
//        @ApiModelProperty("变量中文名")
//        private String label;
//        @ApiModelProperty("最大值")
//        private String max;
//        @ApiModelProperty("最小值")
//        private String min;
//        @ApiModelProperty("单位")
//        private String unit;
//        @ApiModelProperty("是否全局变量")
//        private String isExtern;
//    }
}
