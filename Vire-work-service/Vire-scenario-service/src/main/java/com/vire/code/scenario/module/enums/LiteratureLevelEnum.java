package com.vire.code.scenario.module.enums;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/18 17:12
 */
public enum LiteratureLevelEnum {
    ONE(1, "一级"),
    TWO(2, "二级"),
    THREE(3, "三级"),
    FOUR(4, "四级"),
    ;
    private final Integer code;
    private final String msg;

    LiteratureLevelEnum(Integer code, String msg) {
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
