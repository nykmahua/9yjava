package com.vire.code.behavior.entity.form.v2.behavior.link;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为与节点关联表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-16 16:30:30
 */
@Data
@ApiModel(value = "BehaviorNodeLinkEditRequest", description = "行为与节点关联表修改请求")
public class BehaviorNodeLinkEditRequest {

    @ApiModelProperty(value = "ID", required = false)
    private Long id;

    @ApiModelProperty(value = "行为ID", required = false)
    private Long behaviorId;

    @ApiModelProperty(value = "节点名称(脚本名)", required = false)
    private String nodeName;

    @ApiModelProperty(value = "节点名称(中文)", required = false)
    private String nodeNameCn;

    @ApiModelProperty(value = "节点类型", required = false)
    private String nodeType;

    @ApiModelProperty(value = "父ID", required = false)
    private Long parentId;

    @ApiModelProperty(value = "排序", required = false)
    private Integer sort;

    @ApiModelProperty(value = "变量", required = false)
    private String variables;

    @ApiModelProperty(value = "原始脚本", required = false)
    private String script;

}
