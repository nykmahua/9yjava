package com.vire.code.scenario.scenario.enums;

/**
 * @author liaojc
 * @date 2024/3/25 19:08
 */
public enum PlatformTypeEnum {
    ONE(1, "空中平台"),
    TWO(2, "水面平台"),
    THREE(3, "太空平台"),
    FOUR(4, "地面平台"),
    FIVE(5, "水下平台");

    PlatformTypeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
    private final Integer code;
    private final String msg;

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
