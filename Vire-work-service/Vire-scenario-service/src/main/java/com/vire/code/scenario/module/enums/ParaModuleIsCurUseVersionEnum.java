package com.vire.code.scenario.module.enums;

/**
 * 是否当前可用
 *
 * @author liaojc
 * @date 2024/3/27 16:51
 */
public enum ParaModuleIsCurUseVersionEnum {

    YES(1, "当前使用"),
    NO(0, "当前未使用");


    private final Integer code;
    private final String msg;

    ParaModuleIsCurUseVersionEnum(Integer code, String msg) {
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
