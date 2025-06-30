package com.vire.code.scenario.reviewer.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 用于回访的外场数据
 */
@Data
@TableName(value = "REVIEWER_FILE")
public class ReviewerOuterFile {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "NAME")
    private String name;

    /**
     * 文件ID
     */
    @TableField(value = "FILE_ID")
    private Long fileId;

    @TableField(value = "FILE_TYPE")
    private String fileType;

    @TableField(value = "DATA")
    private String data;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private String createdTime;
}
