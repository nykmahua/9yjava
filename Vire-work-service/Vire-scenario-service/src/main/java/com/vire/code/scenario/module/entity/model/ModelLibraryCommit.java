package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * 模型库提交记录表
 * @author luohuanran@vire.cn
 * @date 2024/12/16 10:03
 */
@Data
@TableName(value = "MODEL_LIBRARY_COMMIT")
public class ModelLibraryCommit {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "LIBRARY_UNIQUE_ID")
    private String libraryUniqueId;

    @TableField(value = "NAME")
    private String name;

    @TableField(value = "DESCRIBED")
    private String described;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private Long createdBy;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;

    /**
     * 对应VCS的commit
     */
    @TableField(value = "COMMIT_HASH")
    private String commitHash;
}
