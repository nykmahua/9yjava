package com.vire.code.behavior.entity.vo.v2.script;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkTree;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BehaviorScriptJSONVO {

    @ApiModelProperty(value = "行为名称")
    private String behaviorName;

    @ApiModelProperty(value = "行为类型")
    private String behaviorType;

    @ApiModelProperty(value = "其余脚本")
    private String otherScript;

    @ApiModelProperty(value = "参数")
    private List<BehaviorVariable> variables;

    @ApiModelProperty(value = "节点信息")
    private List<BehaviorNodeLinkInfo> nodes;


    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BehaviorVariable {

        private String type;

        private String declaration;

        private String value;

    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BehaviorNodeLinkInfo {

        private Long id;

        private String nodeName;

        private String nodeNameCn;

        private Integer nodeType;

        private Long parentId;

        private Integer sort;

        private List<BehaviorVariable> variables;

        private String script;

        private String extraScript;
    }

}
