package com.vire.code.behavior.entity.form.v2.node.library;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NodeLibraryEditScriptRequest {

    @ApiModelProperty(value = "节点ID")
    private Long nodeId;

    @ApiModelProperty(value = "脚本")
    private String script;
}
