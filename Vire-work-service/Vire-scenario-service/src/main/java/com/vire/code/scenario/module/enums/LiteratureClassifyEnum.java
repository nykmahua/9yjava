package com.vire.code.scenario.module.enums;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/18 17:12
 */
public enum LiteratureClassifyEnum {
    PLATFORM(1, "平台"),
    COMPONENT(2, "组件"),
    ;
    private final Integer code;
    private final String msg;

    LiteratureClassifyEnum(Integer code, String msg) {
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
