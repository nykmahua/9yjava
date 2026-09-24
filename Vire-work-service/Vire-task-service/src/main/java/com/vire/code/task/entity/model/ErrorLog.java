package com.vire.code.task.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("ERROR_LOG")
public class ErrorLog {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("FINGERPRINT")
    private String fingerprint;

    @TableField("LEVEL")
    private String level;

    @TableField("ERROR_CODE")
    private String errorCode;

    @TableField("TITLE")
    private String title;

    @TableField("MESSAGE")
    private String message;

    @TableField("EXCEPTION_TYPE")
    private String exceptionType;

    @TableField("STACK_TRACE")
    private String stackTrace;

    @TableField("SERVICE_NAME")
    private String serviceName;

    @TableField("TASK_ID")
    private String taskId;

    @TableField("SCENARIO_ID")
    private String scenarioId;

    @TableField("TRACE_ID")
    private String traceId;

    @TableField("CONTEXT_JSON")
    private String contextJson;

    @TableField("OCCURRENCE_COUNT")
    private Integer occurrenceCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("FIRST_OCCURRED_AT")
    private Date firstOccurredAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("LAST_OCCURRED_AT")
    private Date lastOccurredAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("CREATED_AT")
    private Date createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("UPDATED_AT")
    private Date updatedAt;
}
