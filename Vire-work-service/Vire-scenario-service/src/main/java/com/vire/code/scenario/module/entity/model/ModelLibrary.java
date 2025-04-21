package com.vire.code.scenario.module.entity.model;

import cn.hutool.core.date.DateBetween;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 18:20
 */
@TableName("MODEL_LIBRARY")
@Data
public class ModelLibrary {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField(value = "NAME")
    private String name;

    @TableField(value = "NAME_EN")
    private String nameEn;

    @TableField(value = "FILE_ID")
    private Long fileId;

    @TableField(value = "DESCRIPTION")
    private String description;

    @TableField(value = "LOCAL_PATH")
    private String localPath;

    @TableField(value = "IS_DELETE")
    private Integer isDelete;

    @TableField(value = "UNIQUE_ID")
    private String uniqueId;

    /**
     * MODEL_LIBRARY_VERSION的ID
     */
    @TableField(value = "VERSION_ID")
    private Long versionId;


    /**
     * 该数据的有效提交周期
     */
    @TableField(value = "START_COMMIT_ID")
    private Long startCommitId;
    @TableField(value = "END_COMMIT_ID")
    private Long endCommitId;

    /**
     * 是否公共模型库
     */
    @TableField(value = "IS_COMMON")
    private Integer isCommon;

    /**
     * 同步远程仓库的参数
     */
    @TableField(value = "IS_REMOTE")
    private Integer isRemote;
    @TableField(value = "REMOTE_URI")
    private String remoteUri;
    @TableField(value = "ACCESS_TOKEN")
    private String accessToken;
    @TableField(value = "BRANCH")
    private String branch;
    @TableField(value = "SUB_DIR")
    private String subDir;
    @TableField(value = "STATUS")
    private String status;
    @TableField(value = "LAST_SYNC_COMMIT")
    private String lastSyncCommit;
    /**
     * 执行同步开始时间
     */
    @TableField(value = "SYNC_TIME")
    private String syncTime;
}
