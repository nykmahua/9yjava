package com.vire.code.scenario.version.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

@TableName(value = "VERSION")
@Data
public class Version {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private long id;

    /**
     * 制品文件ID
     */
    @TableField(value = "ARTIFACT_FILE_ID")
    private Long artifactFileId;

    /**
     * 版本号
     */
    @TableField(value = "VERSION_NUMBER")
    private String versionNumber;

    /**
     * 类型
     */
    @TableField(value = "TYPE")
    private int type;

    /**
     * 业务ID
     */
    @TableField(value = "BUSINESS_ID")
    private long businessId;

    /**
     * 更新日志
     */
    @TableField(value = "CHANGE_LOG")
    private String changeLog;

    /**
     * 封面文件ID
     */
    @TableField(value = "COVER_FILE_ID")
    private Long coverFileId;

    /**
     * 发布者ID
     */
    @TableField(value = "PUBLISHER_ID")
    private Long publisherId;


    /**
     * 发布者名称(优先于发布者ID)
     */
    private String publisher;

    /**
     * 发布时间
     */
    @TableField(value = "PUBLISH_TIME")
    private LocalDateTime publishTime;

}