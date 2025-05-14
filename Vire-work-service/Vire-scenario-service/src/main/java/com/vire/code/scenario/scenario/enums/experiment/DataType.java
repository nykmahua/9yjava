package com.vire.code.scenario.scenario.enums.experiment;

/**
 * @author limeijin@vire.cn
 * @since 2025/3/19 9:15
 */
public enum DataType {
    INT,//整数
    DOUBLE,//浮点数
    BOOL,//布尔值
    ENUM;//枚举

    public String dataName() {
        return this.name().toLowerCase();
    }

    public static DataType fromString(String name) {
        return valueOf(name.toUpperCase());
    }
}
