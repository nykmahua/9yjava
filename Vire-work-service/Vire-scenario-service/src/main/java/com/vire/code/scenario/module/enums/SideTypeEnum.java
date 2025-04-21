package com.vire.code.scenario.module.enums;

/**
 * @author liaojc
 * @date 2024/3/25 19:08
 */
public enum SideTypeEnum {
    BLUE("blue", "蓝方"),
    RED("red", "红方"),

    WHITE("white", "白方"),
    BLACK("black", "黑方"),

    GREEN("green", "绿方"),
    PURPLE("purple", "紫方"),

    YELLOW("yellow", "黄方"),
    GREY("grey", "灰方"),

    ORANGE("orange", "橙方"),

    ;

    SideTypeEnum(String code, String msg) {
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

    public static String getCodeByMsg(String msg) {
        for (SideTypeEnum value : SideTypeEnum.values()) {
            if (value.msg.equals(msg)) {
                return value.code;
            }
        }
        return null;
    }

    public static String getMsgByCode(String code) {
        for (SideTypeEnum value : SideTypeEnum.values()) {
            if (value.code.equals(code)) {
                return value.msg;
            }
        }
        return "";
    }
}
