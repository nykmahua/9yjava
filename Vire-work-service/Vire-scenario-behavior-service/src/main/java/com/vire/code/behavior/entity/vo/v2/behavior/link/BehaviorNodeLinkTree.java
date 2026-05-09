package com.vire.code.behavior.entity.vo.v2.behavior.link;

import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorScriptJSONVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class BehaviorNodeLinkTree {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "行为ID")
    private Long behaviorId;

    @ApiModelProperty(value = "节点名称")
    private String nodeName;

    @ApiModelProperty(value = "节点名称(中文)")
    private String nodeNameCn;

    @ApiModelProperty(value = "节点类型")
    private Integer nodeType;

    @ApiModelProperty(value = "父级ID")
    private Long parentId;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "变量")
    private List<BehaviorScriptJSONVO.BehaviorVariable> variables;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "额外脚本")
    private String extraScript;

    @ApiModelProperty(value = "完整路径")
    private String fullPath;

    @ApiModelProperty(value = "子级节点")
    private List<BehaviorNodeLinkTree> children;

    @ApiModelProperty(value = "唯一ID")
    private String uniqueId;
}
