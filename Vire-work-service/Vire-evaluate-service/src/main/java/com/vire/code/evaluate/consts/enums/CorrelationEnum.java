package com.vire.code.evaluate.consts.enums;

import com.vire.code.evaluate.exceptionhandler.EeServiceException;

/**
 * 相关性枚举类
 *
 * @author limeijin@vire.cn
 * @since 2024/8/5 15:59
 */
public enum CorrelationEnum {
    POSITIVE(0, "正相关"),
    NEGATIVE(1, "负相关");

    private final int code;
    private final String name;

    CorrelationEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static CorrelationEnum nameOf(String name) {
        switch (name) {
            case "正相关":
                return POSITIVE;
            case "负相关":
                return NEGATIVE;
            default:
                throw new EeServiceException("相关性只能是正相关或负相关");
        }
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
