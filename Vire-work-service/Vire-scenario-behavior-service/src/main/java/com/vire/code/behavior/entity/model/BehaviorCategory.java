package com.vire.code.behavior.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.mybatis.typehandlers.StringListTypeHandler;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-21 16:07:07
 */
@Data
@TableName(value = "BEHAVIOR_CATEGORY", autoResultMap = true)
public class BehaviorCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("NAME")
    private String name;

    @TableField("PARENT_ID")
    private Long parentId;

    @TableField(value = "BEHAVIOR_TYPE")
    private String behaviorType;

    @TableField(value = "LABEL")
    private String label;

    @TableField(value = "\"DESC\"")
    private String desc;

    @TableField(value = "TAGS", typeHandler = StringListTypeHandler.class)
    private List<String> tags;

    /**
     * 分类体系分类
     */
    @TableField("TYPE")
    private String type;

    /**
     * 树形节点分类
     */
    @TableField(value = "NODE_TYPE")
    private String nodeType;

    /**
     * 从顶层节点至当前节点所有 节点连成的路径, 以","分割, exam: 1,3,4,6
     */
    @TableField(value = "ABSOLUTE_PATH")
    private String absolutePath;

    @TableField(value = "IS_DELETED")
    private Integer isDeleted = CommonConstants.FALSE;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

}
