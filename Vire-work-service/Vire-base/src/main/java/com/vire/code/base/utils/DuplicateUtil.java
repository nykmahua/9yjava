package com.vire.code.base.utils;

import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;

import java.util.function.Function;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/29 19:24
 */
public class DuplicateUtil {

    public static String getUnDuplicateName(String name, Function<String, Boolean> unDuplicateFunction) {
        String time = "";
        int max = 5;
        int current = 1;
        while (true) {
            if (current > max) {
                throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "短时无法不重复的合适场景名称");
            }
            String candidateName = name + time;
            if (unDuplicateFunction.apply(candidateName)) {
                return candidateName;
            }
            time = System.currentTimeMillis() + "";
            current += 1;
        }
    }
}
