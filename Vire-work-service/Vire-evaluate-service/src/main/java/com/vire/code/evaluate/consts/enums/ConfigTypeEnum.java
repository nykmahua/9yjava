package com.vire.code.evaluate.consts.enums;

public enum ConfigTypeEnum {

    ZERO(0, "体系评估"),
    ONE(1, "静态分析"),
    TWO(2, "动态分析");

    private final int code;
    private final String msg;

    ConfigTypeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static String getConfigTypeEnumByCode(Integer code) {
        for (ConfigTypeEnum value : ConfigTypeEnum.values()) {
            if (value.code == code ) {
                return value.msg;
            }
        }
        return null;
    }

    public static Integer getConfigTypeEnumByMsg(String msg) {
        for (ConfigTypeEnum value : ConfigTypeEnum.values()) {
            if (value.msg.equals(msg)) {
                return value.code;
            }
        }
        return null;
    }
}
