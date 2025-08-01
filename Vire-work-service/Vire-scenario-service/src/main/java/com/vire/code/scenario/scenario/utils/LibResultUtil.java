package com.vire.code.scenario.scenario.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.exception.ServiceException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/13 8:41
 */
@Slf4j
public class LibResultUtil {

    public static LibResult validate(String res) {
        if (res == null) {
            throw new ServiceException("处理过程出现异常");
        }
        LibResult libResult;
        try {
            libResult = JacksonUtil.readValue(res, LibResult.class);
        } catch (Exception e) {
            log.error("反序列化异常, {}", res, e);
            throw new ServiceException("反序列化异常" + e.getMessage());
        }
        if (!libResult.isSuccess()) {
            throw new ServiceException(libResult.error);
        }
        return libResult;
    }

    public static <T> List<T> handleList(String res, Class<T> tClass) {
        LibResult libResult = validate(res);
        return JacksonUtil.readListValue(libResult.data, tClass);
    }

    public static <T> T handleObject(String res, Class<T> tClass) {
        LibResult libResult = validate(res);
        return JacksonUtil.readValue(libResult.data, tClass);
    }

    public static <T> T handleObject(String res, TypeReference<T> reference) {
        LibResult libResult = validate(res);
        return JacksonUtil.readValue(libResult.data, reference);
    }

    public static String handleStr(String res) {
        LibResult libResult = validate(res);
        return libResult.data;
    }

    public static boolean isSuccess(String s) {
        try {
            validate(s);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    @Data
    public static class LibResult {
        private int state;
        private String error;
        private String data;

        public boolean isSuccess() {
            return state == 0;
        }
    }
}
