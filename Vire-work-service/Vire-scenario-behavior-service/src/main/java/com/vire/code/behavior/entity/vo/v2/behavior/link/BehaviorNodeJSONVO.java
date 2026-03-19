package com.vire.code.behavior.entity.vo.v2.behavior.link;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BehaviorNodeJSONVO {

    @ApiModelProperty(value = "行为名称")
    private String processorName;

    @ApiModelProperty(value = "行为类型")
    private String processorType;

    @ApiModelProperty(value = "节点")
    private List<BehaviorNode> nodes;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BehaviorNode {

        @ApiModelProperty(value = "节点名称")
        private String nodeName;

        @ApiModelProperty(value = "节点中文名称")
        private String nodeChineseName;

        @ApiModelProperty(value = "节点类型")
        private Integer nodeType;

        @ApiModelProperty(value = "节点ID")
        private Long nodeId;

        @ApiModelProperty(value = "父级节点ID")
        private Long parentId;

        @ApiModelProperty(value = "排序")
        private Integer order;

        @ApiModelProperty(value = "脚本")
        private String script;

        @ApiModelProperty(value = "其余内容")
        private String rawContent;

        @ApiModelProperty(value = "变量")
        private List<BehaviorVariable> variables;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BehaviorVariable {

        @ApiModelProperty(value = "类型")
        private String type;

        @ApiModelProperty(value = "参数名")
        private String declaration;

        @ApiModelProperty(value = "值")
        private String value;
    }


}
