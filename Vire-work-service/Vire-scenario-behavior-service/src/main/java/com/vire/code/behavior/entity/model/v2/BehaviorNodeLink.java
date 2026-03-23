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
 * 行为与节点关联表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-16 16:30:30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BEHAVIOR_NODE_LINK")
@ApiModel(value = "BehaviorNodeLink", description = "行为与节点关联表实体类")
public class BehaviorNodeLink extends BaseEntity {


    /**
     * 行为ID
     */
    @ApiModelProperty("行为ID")
    @TableField("BEHAVIOR_ID")
    private Long behaviorId;


    /**
     * 节点名称(脚本名)
     */
    @ApiModelProperty("节点名称(脚本名)")
    @TableField("NODE_NAME")
    private String nodeName;


    /**
     * 节点名称(中文)
     */
    @ApiModelProperty("节点名称(中文)")
    @TableField("NODE_NAME_CN")
    private String nodeNameCn;


    /**
     * 节点类型
     */
    @ApiModelProperty("节点类型")
    @TableField("NODE_TYPE")
    private Integer nodeType;


    /**
     * 父ID
     */
    @ApiModelProperty("父ID")
    @TableField("PARENT_ID")
    private Long parentId;


    /**
     * 排序
     */
    @ApiModelProperty("排序")
    @TableField("SORT")
    private Integer sort;


    /**
     * 变量
     */
    @ApiModelProperty("变量")
    @TableField("VARIABLES")
    private String variables;


    /**
     * 原始脚本
     */
    @ApiModelProperty("原始脚本")
    @TableField("SCRIPT")
    private String script;

    @ApiModelProperty(value = "额外脚本")
    @TableField("EXTRA_SCRIPT")
    private String extraScript;

}
