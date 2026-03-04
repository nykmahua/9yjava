package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 仿真想定表实体类
 * </p>
 *
 * @author vire
 * @date 2024-05-14 21:00:56
 */
@Data
@TableName("sxd_scenario")
public class Scenario implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 想定创建者
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 所属组ID
     */
    @TableField("group_id")
    private Long groupId;

    /**
     * 想定名称
     */
    @TableField("scenario_name")
    private String scenarioName;

    /**
     * 描述信息
     */
    @TableField("described")
    private String described;

    /**
     * 创建时间
     */
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 创建人
     */
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField(value = "IS_DELETE")
    private Integer isDelete;

    @TableField(value = "COVER_URL")
    private String coverUrl;

    /**
     * 正在使用的想定文件id
     */
    @TableField(value = "FILE_ID")
    private Long fileId;
    @TableField(value = "IS_CASE")
    private Integer isCase;

    public Integer getIsCase() {
        return isCase;
    }

    public Scenario setIsCase(Integer isCase) {
        this.isCase = isCase;
        return this;
    }

    /**
     * 启动文件列表
     */
    @TableField(value = "START_UP_TXT")
    private String startUpTxt;

    /**
     * 启动文件列表
     */
    @TableField(value = "USED_START_TXT")
    private String usedStartTxt;


    /**
     * 标签信息
     */
    @TableField(value = "TAGS")
    private String tags;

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

    @TableField(value = "SYNC_TIME")
    private String syncTime;

    @TableField(value = "VERSION_ID")
    private Long versionId;

    @TableField(value = "AUTHOR")
    private String author;

    @TableField(value = "SCENARIO_FORMAT")
    private String scenarioFormat;

    /**
     * 加密想定序列号
     */
    @TableField(value = "SERIAL_NUMBER")
    private String serialNumber;


    /**
     * 加密想定激活码
     */
    @TableField(value = "ACTIVATION_CODE")
    private String activationCode;

}
