package com.vire.code.evaluate.consts.enums;

import com.vire.code.evaluate.exceptionhandler.EeServiceException;

/**
 * 数据类型枚举类
 *
 * @author limeijin@vire.cn
 * @since 2024/7/31 14:06
 */
public enum DataTypeEnum {
    DOUBLE("浮点", "double"),
    INT("整数", "int");

    private final String name;
    private final String englishName;

    DataTypeEnum(String name, String englishName) {
        this.name = name;
        this.englishName = englishName;
    }

    public static String toEnglishName(String name) {
        switch (name) {
            case "浮点":
                return DOUBLE.englishName;
            case "整数":
                return INT.englishName;
            default:
                throw new EeServiceException("错误数据类型名称:" + name);
        }
    }

    public String getName() {
        return name;
    }

    public String getEnglishName() {
        return englishName;
    }
}
