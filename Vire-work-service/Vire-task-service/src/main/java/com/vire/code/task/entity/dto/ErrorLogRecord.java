package com.vire.code.task.entity.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ErrorLogRecord {

    private String level;
    private String errorCode;
    private String title;
    private String message;
    private String exceptionType;
    private String stackTrace;
    private String serviceName;
    private String taskId;
    private String scenarioId;
    private String traceId;
    private Map<String, Object> context;
    private Throwable throwable;
}
