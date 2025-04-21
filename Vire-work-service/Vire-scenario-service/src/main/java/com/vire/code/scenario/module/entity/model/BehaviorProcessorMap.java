package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/26 17:34
 */
@Data
@TableName(value = "EP_BEHAVIOR_PROCESSOR_MAP")
public class BehaviorProcessorMap {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;
    @TableField(value = "BEHAVIOR_NAME")
    private String behaviorName;
    @TableField(value = "PROCESSOR_ID")
    private Long processorId;
    @TableField(value = "PROCESSOR_NAME")
    private String processorName;
    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private Long createdBy;
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;
    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;
    @TableField(value = "LIBRARY_ID")
    private Long libraryId;

    @TableField(value = "START_COMMIT_ID")
    private Long startCommitId;
    @TableField(value = "END_COMMIT_ID")
    private Long endCommitId;
    @TableField(value = "MODEL_UNIQUE_ID")
    private String modelUniqueId;
    @TableField(value = "LIBRARY_UNIQUE_ID")
    private String libraryUniqueId;

    @TableField("IS_DELETED")
    private Integer isDeleted;
}
