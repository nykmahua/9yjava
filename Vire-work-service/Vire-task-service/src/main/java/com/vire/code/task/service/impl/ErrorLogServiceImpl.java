package com.vire.code.task.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.task.entity.dto.ErrorLogRecord;
import com.vire.code.task.entity.form.ErrorLogQueryForm;
import com.vire.code.task.entity.model.ErrorLog;
import com.vire.code.task.entity.vo.ErrorLogListVo;
import com.vire.code.task.entity.vo.ErrorLogStatisticsVo;
import com.vire.code.task.mapper.ErrorLogMapper;
import com.vire.code.task.service.IErrorLogService;
import com.vire.code.task.utils.ErrorFingerprintGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
public class ErrorLogServiceImpl extends ServiceImpl<ErrorLogMapper, ErrorLog> implements IErrorLogService {

    private static final String DEFAULT_LEVEL = "ERROR";
    private static final String DEFAULT_ERROR_CODE = "10002";

    @Value("${spring.application.name:task-service}")
    private String currentServiceName;

    @Override
    public void record(ErrorLogRecord record) {
        if (record == null) {
            return;
        }
        try {
            ErrorLog errorLog = buildErrorLog(record);
            try {
                baseMapper.upsert(errorLog);
            } catch (DuplicateKeyException e) {
                // 两个并发事务首次写入同一指纹时，唯一索引冲突后改为聚合更新。
                baseMapper.updateExisting(errorLog);
            }
        } catch (Exception e) {
            // 报错日志记录失败不能覆盖原始异常，也不能改变原有异常处理流程。
            log.error("保存报错日志失败", e);
        }
    }

    @Override
    public ErrorLogStatisticsVo statistics() {
        Date todayStart = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date recentSevenDaysStart = Date.from(LocalDate.now().minusDays(6)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());

        long totalCount = count();
        long todayCount = count(new LambdaQueryWrapper<ErrorLog>()
                .ge(ErrorLog::getLastOccurredAt, todayStart));
        long recentSevenDaysCount = count(new LambdaQueryWrapper<ErrorLog>()
                .ge(ErrorLog::getLastOccurredAt, recentSevenDaysStart));
        return new ErrorLogStatisticsVo(totalCount, todayCount, recentSevenDaysCount);
    }

    @Override
    public ResultPage<ErrorLogListVo> list(ErrorLogQueryForm queryForm) {
        LambdaQueryWrapper<ErrorLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ErrorLog::getId, ErrorLog::getLevel, ErrorLog::getTitle,
                ErrorLog::getServiceName, ErrorLog::getTaskId, ErrorLog::getScenarioId,
                ErrorLog::getOccurrenceCount, ErrorLog::getFirstOccurredAt, ErrorLog::getLastOccurredAt);
        if (StringUtils.isNotBlank(queryForm.getScenarioId())) {
            queryWrapper.eq(ErrorLog::getScenarioId, queryForm.getScenarioId().trim());
        }
        if (StringUtils.isNotBlank(queryForm.getLevel())) {
            queryWrapper.eq(ErrorLog::getLevel, queryForm.getLevel().trim().toUpperCase());
        }
        queryWrapper.orderByDesc(ErrorLog::getLastOccurredAt, ErrorLog::getId);
        Page<ErrorLog> page = page(queryForm.page(ErrorLog.class), queryWrapper);
        return ResultPage.fromPage(page, errorLog -> {
            ErrorLogListVo result = new ErrorLogListVo();
            result.setId(errorLog.getId());
            result.setLevel(errorLog.getLevel());
            result.setTitle(errorLog.getTitle());
            result.setServiceName(errorLog.getServiceName());
            result.setTaskId(errorLog.getTaskId());
            result.setScenarioId(errorLog.getScenarioId());
            result.setOccurrenceCount(errorLog.getOccurrenceCount());
            result.setFirstOccurredAt(errorLog.getFirstOccurredAt());
            result.setLastOccurredAt(errorLog.getLastOccurredAt());
            return result;
        });
    }

    private ErrorLog buildErrorLog(ErrorLogRecord record) {
        Throwable rootCause = rootCause(record.getThrowable());
        String serviceName = limit(defaultIfBlank(record.getServiceName(), currentServiceName), 100);
        String errorCode = limit(defaultIfBlank(record.getErrorCode(), DEFAULT_ERROR_CODE), 100);
        String exceptionType = limit(resolveExceptionType(record, rootCause), 255);
        String title = limit(resolveTitle(record, rootCause), 255);
        Date occurredAt = new Date();

        ErrorLog errorLog = new ErrorLog();
        errorLog.setFingerprint(ErrorFingerprintGenerator.generate(serviceName, errorCode, exceptionType, title));
        errorLog.setLevel(limit(defaultIfBlank(record.getLevel(), DEFAULT_LEVEL), 20));
        errorLog.setErrorCode(errorCode);
        errorLog.setTitle(title);
        errorLog.setMessage(resolveMessage(record, rootCause));
        errorLog.setExceptionType(exceptionType);
        errorLog.setStackTrace(resolveStackTrace(record));
        errorLog.setServiceName(serviceName);
        errorLog.setTaskId(limit(record.getTaskId(), 100));
        errorLog.setScenarioId(limit(record.getScenarioId(), 100));
        errorLog.setTraceId(limit(resolveTraceId(record.getTraceId()), 100));
        errorLog.setContextJson(record.getContext() == null ? null : JSON.toJSONString(record.getContext()));
        errorLog.setOccurrenceCount(1);
        errorLog.setFirstOccurredAt(occurredAt);
        errorLog.setLastOccurredAt(occurredAt);
        errorLog.setCreatedAt(occurredAt);
        errorLog.setUpdatedAt(occurredAt);
        return errorLog;
    }

    private String resolveExceptionType(ErrorLogRecord record, Throwable rootCause) {
        if (StringUtils.isNotBlank(record.getExceptionType())) {
            return record.getExceptionType();
        }
        return rootCause == null ? "UnknownException" : rootCause.getClass().getName();
    }

    private String resolveTitle(ErrorLogRecord record, Throwable rootCause) {
        if (StringUtils.isNotBlank(record.getTitle())) {
            return record.getTitle();
        }
        if (rootCause != null && StringUtils.isNotBlank(rootCause.getMessage())) {
            return firstLine(rootCause.getMessage());
        }
        return rootCause == null ? "未知异常" : rootCause.getClass().getSimpleName();
    }

    private String resolveMessage(ErrorLogRecord record, Throwable rootCause) {
        if (StringUtils.isNotBlank(record.getMessage())) {
            return record.getMessage();
        }
        return rootCause == null ? null : rootCause.getMessage();
    }

    private String resolveStackTrace(ErrorLogRecord record) {
        if (StringUtils.isNotBlank(record.getStackTrace())) {
            return record.getStackTrace();
        }
        if (record.getThrowable() == null) {
            return null;
        }
        StringWriter writer = new StringWriter();
        record.getThrowable().printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }

    private String resolveTraceId(String traceId) {
        if (StringUtils.isNotBlank(traceId)) {
            return traceId;
        }
        String[] keys = {"traceId", "trace_id", "X-B3-TraceId"};
        for (String key : keys) {
            String value = MDC.get(key);
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return UUID.randomUUID().toString().replace("-", "");
    }

    private Throwable rootCause(Throwable throwable) {
        Throwable result = throwable;
        while (result != null && result.getCause() != null && result.getCause() != result) {
            result = result.getCause();
        }
        return result;
    }

    private String firstLine(String value) {
        int lineBreakIndex = value.indexOf('\n');
        String firstLine = lineBreakIndex < 0 ? value : value.substring(0, lineBreakIndex);
        return firstLine.replace("\r", "").trim();
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return StringUtils.isBlank(value) ? defaultValue : value.trim();
    }

    private String limit(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
