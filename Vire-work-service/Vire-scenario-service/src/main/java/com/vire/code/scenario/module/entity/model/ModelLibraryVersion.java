package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 模型库版本表
 *
 * @author luohuanran@vire.cn
 * @date 2024/12/16 10:04
 */
@Data
@TableName(value = "MODEL_LIBRARY_VERSION")
public class ModelLibraryVersion {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 对应分支
     */
    @ApiModelProperty(value = "模型版本名称")
    @TableField(value = "NAME")
    private String name;

    @TableField(value = "DESCRIBED")
    @ApiModelProperty(value = "模型版本描述")
    private String described;

    @TableField(value = "LIBRARY_UNIQUE_ID")
    private String libraryUniqueId;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private Long createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;

    /**
     * MODEL_LIBRARY_COMMIT的ID
     */
    @TableField(value = "COMMIT_ID")
    private Long commitId;

    @TableField(value = "COMMIT_HASH")
    private String commitHash;
}
