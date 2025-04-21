package com.vire.code.base.exceptionhandle;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.base.exception.ServiceWarnException;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.DefaultGlobalExceptionHandlerAdvice;
import com.vire.code.exception.ErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.messaging.handler.annotation.support.MethodArgumentTypeMismatchException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 全局错误配置信息
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends DefaultGlobalExceptionHandlerAdvice {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(value = {RuntimeException.class})
    public Result<?> runtimeException(RuntimeException e) {
        LOG.error("runtimeException:" + e.getMessage(), e);

        if (StrUtil.containsAny(e.getMessage(), "MySQLSyntaxErrorException", "SQLException")) {
            return Result.fail(SystemErrorType.DATABASE_ERROR, "数据库异常,请检查数据库连接是否正常");
        }
        if (StrUtil.contains(e.getMessage(), "com.netflix.client.ClientException")) {
            return Result.fail(SystemErrorType.GATEWAY_NOT_FOUND_SERVICE, "远程服务调用异常!");
        }

        return Result.fail(SystemErrorType.SYSTEM_ERROR, e.getMessage());
    }

    /**
     * 方法参数类型匹配异常
     */
    @ExceptionHandler(value = MethodArgumentTypeMismatchException.class)
    public Result<?> missingServletRequestParameterException(MethodArgumentTypeMismatchException exception) {
        LOG.error("missing method argument type mismatch exception", exception);
        String[] message = exception.getMessage().split("\'");
        return Result.fail(SystemErrorType.ARGUMENT_NOT_VALID, message.length > 1 ? "参数类型错误" + message[1] : "参数类型错误");
    }

    @ExceptionHandler(value = {MaxUploadSizeExceededException.class})
    public Result<?> uploadFileSizeLimitException(MaxUploadSizeExceededException exception) {
        LOG.error("upload file size limit, ", exception);
        return Result.fail(SystemErrorType.UPLOAD_FILE_SIZE_LIMIT);
    }

    @ExceptionHandler(value = {MultipartException.class})
    public Result<?> uploadFileLimitException(MultipartException exception) {
        LOG.error("upload file error, ", exception);
        return Result.fail(SystemErrorType.UPLOAD_FILE_SIZE_LIMIT, "文件上传异常");
    }

    @ExceptionHandler({BindException.class})
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleBindException(BindException exception) {
        LOG.error("参数绑定错误, ", exception);
        String defaultMsg;
        List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();
        if (CollectionUtil.isNotEmpty(fieldErrors)) {
            defaultMsg = fieldErrors.stream()
                    .map(e -> "参数(" + e.getField() + ")错误：" + e.getRejectedValue())
                    .collect(Collectors.joining(", "));
        } else {
            defaultMsg = "参数错误：" + exception.getBindingResult()
                    .getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .collect(Collectors.joining("，"));
        }
        return Result.fail(SystemErrorType.ARGUMENT_NOT_VALID, defaultMsg);
    }

    @SuppressWarnings("deprecation")
    @ExceptionHandler(ServiceException.class)
    public Result<?> serviceException(ServiceException e, @Autowired(required = false) HttpServletResponse response) {
        LOG.error("业务异常", e);
        ErrorType errorType = e.getErrorType();
        response.setHeader("Content-Type", MediaType.APPLICATION_JSON_UTF8_VALUE);
        String msg;
        if (!StringUtils.isBlank(e.getMessage())) {
            msg = e.getMessage();
        } else {
            msg = errorType.getMsg();
        }
        return wrap(Result.fail(e.getErrorType().getCode(), msg));
    }

    @ExceptionHandler(ServiceWarnException.class)
    public Result<?> serviceWarnException(ServiceWarnException e, @Autowired(required = false) HttpServletResponse response) {
        LOG.error("业务警告", e);
        ErrorType errorType = e.getErrorType();
        response.setHeader("Content-Type", MediaType.APPLICATION_JSON_UTF8_VALUE);
        String msg;
        if (!StringUtils.isBlank(e.getMessage())) {
            msg = e.getMessage();
        } else {
            msg = errorType.getMsg();
        }
        Result<Object> result = new Result<>();
        result.setCode(e.getErrorType().getCode());
        result.setMsg(msg);
        return wrap(result);
    }

    private Result<?> wrap(Result<?> result) {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.nonNull(requestAttributes) && Objects.nonNull(requestAttributes.getResponse())) {
            String debugData = requestAttributes.getResponse().getHeader("DEBUG_INFO");
            if (StringUtils.isNotBlank(debugData)) {
                DebugResult debugResult = BeanUtil.copyProperties(result, DebugResult.class);
                try {
                    JsonNode jsonNode = new ObjectMapper().readTree(debugData);
                    debugResult.setDebug(jsonNode);
                    // 清除返回头里的内容
                    requestAttributes.getResponse().setHeader("DEBUG_INFO", null);
                    return debugResult;
                } catch (JsonProcessingException ignore) {
                }
            }
        }
        return result;
    }

    public static class DebugResult extends Result {
        private JsonNode debug;

        public JsonNode getDebug() {
            return debug;
        }

        public DebugResult setDebug(JsonNode debug) {
            this.debug = debug;
            return this;
        }
    }


}
