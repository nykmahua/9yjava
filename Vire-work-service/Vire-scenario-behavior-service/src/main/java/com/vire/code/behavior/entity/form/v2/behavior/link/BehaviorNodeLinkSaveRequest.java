package com.vire.code.behavior.entity.form.v2.behavior.link;


import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 行为与节点关联表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-16 16:30:30
 */
@Data
@ApiModel(value = "BehaviorNodeLinkSaveRequest", description = "行为与节点关联表创建请求")
public class BehaviorNodeLinkSaveRequest {

    @ApiModelProperty(value = "行为ID")
    private Long behaviorId;

    @ApiModelProperty(value = "节点名称(脚本名)", required = false)
    private String nodeName;

    @ApiModelProperty(value = "节点名称(中文)", required = false)
    private String nodeNameCn;

    @ApiModelProperty(value = "节点类型", required = false)
    private Integer nodeType;

    @ApiModelProperty(value = "父ID", required = false)
    private Long parentId;

    @ApiModelProperty(value = "排序", required = false)
    private Integer sort;

    @ApiModelProperty(value = "变量", required = false)
    private List<BehaviorParam> variables;

    @ApiModelProperty(value = "原始脚本", required = false)
    private String script;

    @ApiModelProperty(value = "扩展脚本")
    private String extraScript;

    @ApiModelProperty(value = "完整路径")
    private String fullPath;

}
