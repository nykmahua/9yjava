package com.vire.code.behavior.entity.form.v2.behavior.link;

import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorParamSaveRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class BehaviorNodeLinkBatchSaveRequest {

    @ApiModelProperty(value = "行为ID",required = true)
    private Long behaviorId;

    @ApiModelProperty(value = "节点JSON",required = true)
    private String behaviorJSON;

    @ApiModelProperty(value = "节点数据")
    private BehaviorNodeLinkRequest behaviorNodeLinkRequests;


    @Data
    public static class BehaviorNodeLinkRequest {

        @ApiModelProperty(value = "节点ID")
        private String nodeId;

        @ApiModelProperty(value = "节点类型",required = true)
        @NotNull(message = "节点类型")
        private Integer nodeType;

        @ApiModelProperty(value = "父级节点ID")
        private String parentId;

        @ApiModelProperty(value = "节点名称")
        private String nodeName;

        @ApiModelProperty(value = "节点名称(中文)")
        private String nodeNameCn;

        @ApiModelProperty(value = "参数")
        private List<BehaviorParamSaveRequest> variables;

        @ApiModelProperty(value = "子集")
        private List<BehaviorNodeLinkRequest> children;
    }
}
