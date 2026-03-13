package com.vire.code.behavior.entity.vo.v2.node.group;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 节点分组表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "NodeGroupInfoVO", description = "节点分组表InfoVO")
public class NodeGroupInfoVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 节点分组名称
     */
    @ApiModelProperty("节点分组名称")
    private String name;

    /**
     * 节点分组类型
     */
    @ApiModelProperty("节点分组类型")
    private String nodeGroupType;

    /**
     * 逻辑删除
     */
    @ApiModelProperty("逻辑删除")
    private String isDelete;

}
