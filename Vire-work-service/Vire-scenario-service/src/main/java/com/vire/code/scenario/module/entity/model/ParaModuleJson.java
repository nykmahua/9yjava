package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/7 10:46
 */
@TableName("EP_PARA_MODULE_JSON")
@Data
public class ParaModuleJson {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "MODULE_ID")
    private Long moduleId;

    @TableField(value = "MODEL_UNIQUE_ID")
    private String modelUniqueId;

    @TableField("DETAIL")
    private String detail;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField(value = "START_COMMIT_ID")
    private Long startCommitId;
    @TableField(value = "END_COMMIT_ID")
    private Long endCommitId;

    @TableField("IS_DELETED")
    private Integer isDeleted;
    @TableField(value = "LIBRARY_UNIQUE_ID")
    private String libraryUniqueId;

}
