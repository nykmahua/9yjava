package com.vire.code.behavior.entity.model.v2;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 节点分组表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("NODE_GROUP")
@ApiModel(value = "NodeGroup", description = "节点分组表实体类")
public class NodeGroup extends BaseEntity {


    /**
     * 节点分组名称
     */
    @ApiModelProperty("节点分组名称")
    @TableField("NAME")
    private String name;


    /**
     * 节点分组类型
     */
    @ApiModelProperty("节点分组类型")
    @TableField("NODE_GROUP_TYPE")
    private String nodeGroupType;

    @ApiModelProperty(value = "唯一ID")
    @TableField("UNIQUE_ID")
    private String uniqueId;

}
