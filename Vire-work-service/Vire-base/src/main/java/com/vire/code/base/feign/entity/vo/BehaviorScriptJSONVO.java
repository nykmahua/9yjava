package com.vire.code.base.feign.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BehaviorScriptJSONVO {

    @ApiModelProperty(value = "行为ID")
    private Long behaviorId;

    @ApiModelProperty(value = "行为名称")
    private String behaviorName;

    @ApiModelProperty(value = "行为类型")
    private String behaviorType;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "完整路径")
    private String fullPath;

    @ApiModelProperty(value = "参数")
    private List<BehaviorVariable> variables;

    @ApiModelProperty(value = "节点信息")
    private List<BehaviorNodeLinkInfo> nodes;


    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BehaviorVariable {

        @ApiModelProperty(value = "参数类型")
        private String paramType;

        @ApiModelProperty(value = "参数名称")
        private String paramName;

        @ApiModelProperty(value = "参数值")
        private String paramValue;

        @ApiModelProperty(value = "是否可编辑")
        private String isEditable;

        @ApiModelProperty(value = "备注")
        private String remark;

        @ApiModelProperty(value = "排序")
        private Integer sort;

    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BehaviorNodeLinkInfo {

        @ApiModelProperty(value = "节点ID")
        private Long id;

        @ApiModelProperty(value = "节点名称")
        private String nodeName;

        @ApiModelProperty(value = "节点名称(中文)")
        private String nodeNameCn;

        @ApiModelProperty(value = "节点类型")
        private Integer nodeType;

        @ApiModelProperty(value = "父节点ID")
        private Long parentId;

        @ApiModelProperty(value = "排序")
        private Integer sort;

        @ApiModelProperty(value = "节点参数")
        private List<BehaviorVariable> variables;

        @ApiModelProperty(value = "脚本")
        private String script;

        @ApiModelProperty(value = "额外脚本")
        private String extraScript;

        @ApiModelProperty(value = "完整路径")
        private String fullPath;
    }

}
