package com.vire.code.scenario.scenario.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 平台行为树
 *
 * @author limeijin@vire.cn
 * @since 2024/11/27 10:12
 */
@Data
public class PlatformBehaviorTreeVo {
    @ApiModelProperty("平台名称")
    private String platName;
    @ApiModelProperty("平台行为树列表")
    private List<BehaviorTree> platBehaviorTree = new ArrayList<>();

    @Data
    static public class BehaviorTree {
        @ApiModelProperty("行为树名称")
        private String behaviorTreeName;
        @ApiModelProperty("节点列表")
        private List<BehaviorNode> behaviorTreeNode = new ArrayList<>();
    }

    @Data
    static public class BehaviorNode {
        @ApiModelProperty("节点id")
        @JsonProperty("id")
        private String id;
        @ApiModelProperty("父节点id")
        private String parentId;
        @ApiModelProperty("节点名称")
        private String name;
        @ApiModelProperty("节点类型")
        private String type;
        @ApiModelProperty("节点描述")
        private String describe;
        @ApiModelProperty("属性")
        private List<String> attributes;
        @ApiModelProperty("节点变量")
        private List<Param> scriptVariable = new ArrayList<>();
        @ApiModelProperty(value = "behavior_node节点对应的文件")
        private String sourceFile;
    }

    @Data
    static public class Param {
        @ApiModelProperty("变量名称")
        private String varName;
        @ApiModelProperty("变量值")
        private String varValue;
        @ApiModelProperty("变量类型")
        private String varType;
        @ApiModelProperty("变量中文名")
        private String varChineseName;
        @ApiModelProperty("变量注释")
        private String varComment;
    }

}
