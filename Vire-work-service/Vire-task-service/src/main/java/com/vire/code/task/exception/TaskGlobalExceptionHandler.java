package com.vire.code.task.exception;

import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.BaseException;
import com.vire.code.exception.DefaultGlobalExceptionHandlerAdvice;
import com.vire.code.task.entity.dto.ErrorLogRecord;
import com.vire.code.task.service.IErrorLogService;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class TaskGlobalExceptionHandler extends DefaultGlobalExceptionHandlerAdvice {

    @Autowired
    private IErrorLogService errorLogService;

    @Override
    @ExceptionHandler(RuntimeException.class)
    public Result runtimeException(RuntimeException exception) {
        record(exception);
        return super.runtimeException(exception);
    }

    @Override
    @ExceptionHandler(Exception.class)
    public Result exception(Exception exception) {
        record(exception);
        return super.exception(exception);
    }

    @Override
    @ExceptionHandler(BaseException.class)
    public Result baseException(BaseException exception) {
        record(exception);
        return super.baseException(exception);
    }

    @Override
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result missingServletRequestParameterException(MissingServletRequestParameterException exception) {
        record(exception);
        return super.missingServletRequestParameterException(exception);
    }

    @Override
    @ExceptionHandler(MultipartException.class)
    public Result uploadFileLimitException(MultipartException exception) {
        record(exception);
        return super.uploadFileLimitException(exception);
    }

    @Override
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result serviceException(MethodArgumentNotValidException exception) {
        record(exception);
        return super.serviceException(exception);
    }

    @Override
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result handleBindException(BindException exception) {
        record(exception);
        return super.handleBindException(exception);
    }

    @Override
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result handleBindGetException(ConstraintViolationException exception) {
        record(exception);
        return super.handleBindGetException(exception);
    }

    @Override
    @ExceptionHandler(IllegalStateException.class)
    public Result illegalStateException(HttpServletRequest request, IllegalStateException exception) {
        record(exception);
        return super.illegalStateException(request, exception);
    }

    @Override
    @ExceptionHandler(PersistenceException.class)
    public Result persistenceException(PersistenceException exception) {
        record(exception);
        return super.persistenceException(exception);
    }

    @Override
    @ExceptionHandler(DuplicateKeyException.class)
    public Result duplicateKeyException(DuplicateKeyException exception) {
        record(exception);
        return super.duplicateKeyException(exception);
    }

    @Override
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result dataIntegrityViolationException(DataIntegrityViolationException exception,
                                                   HttpServletRequest request) {
        record(exception);
        return super.dataIntegrityViolationException(exception, request);
    }

    @Override
    @ExceptionHandler(ServletException.class)
    public Result servletException(HttpServletRequest request, ServletException exception) {
        record(exception);
        return super.servletException(request, exception);
    }

    @Override
    @ExceptionHandler(Throwable.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result throwable(Throwable throwable) {
        record(throwable);
        return super.throwable(throwable);
    }

    private void record(Throwable throwable) {
        HttpServletRequest request = currentRequest();
        Map<String, Object> context = new LinkedHashMap<>();
        String taskId = null;
        String scenarioId = null;
        String traceId = null;
        if (request != null) {
            context.put("method", request.getMethod());
            context.put("requestUri", request.getRequestURI());
            taskId = firstNotBlank(request.getParameter("taskId"), request.getHeader("X-Task-Id"));
            scenarioId = firstNotBlank(request.getParameter("scenarioId"), request.getHeader("X-Scenario-Id"));
            traceId = firstNotBlank(request.getHeader("X-Trace-Id"), request.getHeader("X-B3-TraceId"));
        }

        errorLogService.record(ErrorLogRecord.builder()
                .level("ERROR")
                .errorCode(resolveErrorCode(throwable))
                .taskId(taskId)
                .scenarioId(scenarioId)
                .traceId(traceId)
                .context(context)
                .throwable(throwable)
                .build());
    }

    private String resolveErrorCode(Throwable throwable) {
        if (throwable instanceof BaseException) {
            return String.valueOf(((BaseException) throwable).getErrorType().getCode());
        }
        if (throwable instanceof MissingServletRequestParameterException
                || throwable instanceof MethodArgumentNotValidException
                || throwable instanceof BindException
                || throwable instanceof ConstraintViolationException
                || throwable instanceof IllegalStateException) {
            return String.valueOf(SystemErrorType.ARGUMENT_NOT_VALID.getCode());
        }
        if (throwable instanceof MultipartException) {
            return String.valueOf(SystemErrorType.UPLOAD_FILE_SIZE_LIMIT.getCode());
        }
        if (throwable instanceof DuplicateKeyException) {
            return String.valueOf(SystemErrorType.DUPLICATE_PRIMARY_KEY.getCode());
        }
        if (throwable instanceof PersistenceException || throwable instanceof DataIntegrityViolationException) {
            return String.valueOf(SystemErrorType.DATABASE_ERROR.getCode());
        }
        return String.valueOf(SystemErrorType.SYSTEM_ERROR.getCode());
    }

    private HttpServletRequest currentRequest() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes)) {
            return null;
        }
        return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
    }

    private String firstNotBlank(String first, String second) {
        return StringUtils.isNotBlank(first) ? first : second;
    }
}
