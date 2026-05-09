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
 * 节点库实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("NODE_LIBRARY")
@ApiModel(value = "NodeLibrary", description = "节点库实体类")
public class NodeLibrary extends BaseEntity {


    /**
     * 节点名称
     */
    @ApiModelProperty("节点名称")
    @TableField("NODE_NAME")
    private String nodeName;


    /**
     * 节点类型
     */
    @ApiModelProperty("节点类型")
    @TableField("NODE_TYPE")
    private String nodeType;


    /**
     * 标签
     */
    @ApiModelProperty("标签")
    @TableField("TAGS")
    private String tags;

    /**
     * 节点组ID
     */
    @ApiModelProperty(value = "节点组ID")
    @TableField("GROUP_ID")
    private Long groupId;

    @ApiModelProperty(value = "脚本")
    @TableField("SCRIPT")
    private String script;

    @ApiModelProperty(value = "节点名称(中文)")
    @TableField("NODE_NAME_CN")
    private String nodeNameCn;

    @ApiModelProperty(value = "唯一ID")
    @TableField("UNIQUE_ID")
    private String uniqueId;
}
