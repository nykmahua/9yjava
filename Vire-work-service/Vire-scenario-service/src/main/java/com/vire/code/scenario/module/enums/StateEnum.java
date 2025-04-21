package com.vire.code.scenario.module.enums;

/**
 * @author liaojc
 * @date 2024/3/29 15:47
 */
public enum StateEnum {


    UNKNOWN("unknown", "未定义");

    StateEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    private final String code;
    private final String msg;

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
