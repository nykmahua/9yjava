package com.vire.code.behavior.entity.form.v2.node.group;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 节点分组表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "NodeGroupEditRequest", description = "节点分组表修改请求")
public class NodeGroupEditRequest {

    @ApiModelProperty(value = "ID", required = true)
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "节点分组名称", required = true)
    @NotBlank(message = "节点分组名称不能为空")
    private String name;

    @ApiModelProperty(value = "节点分组类型", required = true)
    @NotBlank(message = "节点分组类型不能为空")
    private String nodeGroupType;

}
