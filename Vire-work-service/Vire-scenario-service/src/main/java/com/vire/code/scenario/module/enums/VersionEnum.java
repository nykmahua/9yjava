package com.vire.code.scenario.module.enums;

/**
 * @author liaojc
 * @date 2024/3/29 15:25
 */
public enum VersionEnum {

    ONE("1.0.0", "第一版");

    VersionEnum(String code, String msg) {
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
