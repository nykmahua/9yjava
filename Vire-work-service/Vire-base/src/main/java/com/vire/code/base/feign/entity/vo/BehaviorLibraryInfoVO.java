package com.vire.code.base.feign.entity.vo;

import com.vire.code.base.entity.WSFScript;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class BehaviorLibraryInfoVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("行为名称")
    private String behaviorName;

    @ApiModelProperty("行为类型")
    private String behaviorType;

    @ApiModelProperty("标签")
    private List<String> tags;

    @ApiModelProperty("行为组ID")
    private Long groupId;

    @ApiModelProperty(value = "行为JSON")
    private String behaviorJSON;

    @ApiModelProperty(value = "行为节点")
    private BehaviorNodeLinkTree behaviorNodeLinkTree;

    @ApiModelProperty(value = "脚本")
    private List<WSFScript> script;

    @ApiModelProperty(value = "唯一ID")
    private String uniqueId;

    @ApiModelProperty(value = "参数")
    private List<BehaviorParamInfoVO> variables;

    @ApiModelProperty(value = "原脚本")
    private String originalScript;

    @ApiModelProperty(value = "节点集合（用于想定编辑任务分配比对参数是否修改）")
    private List<BehaviorNodeLinkInfoVO> behaviorNodeLinkList;
}
