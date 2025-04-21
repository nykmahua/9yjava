package com.vire.code.scenario.module.enums;

/**
 * @author liaojc
 * @date 2024/3/29 16:03
 */
public enum OperationEnum {

    NEW_CREATE("新建", "新建"),
    UPDATE("修改", "修改");

    OperationEnum(String code, String msg) {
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
