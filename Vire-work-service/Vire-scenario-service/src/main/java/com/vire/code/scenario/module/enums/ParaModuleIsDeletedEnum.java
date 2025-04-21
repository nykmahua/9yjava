package com.vire.code.scenario.module.enums;

/**
 * 是否删除
 *
 * @author liaojc
 * @date 2024/3/27 16:50
 */
public enum ParaModuleIsDeletedEnum {
    YES(1, "已删除"),
    NO(2, "未删除");


    private final Integer code;
    private final String msg;

    ParaModuleIsDeletedEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
