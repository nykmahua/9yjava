package com.vire.code.task.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class ErrorLogListVo {

    private Long id;
    private String level;
    private String title;
    private String serviceName;
    private String taskId;
    private String scenarioId;
    private Integer occurrenceCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date firstOccurredAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastOccurredAt;
}
