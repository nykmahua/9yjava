package com.vire.code.scenario.scenario.enums;

public enum FormationEnum {

    blue("blue", "蓝方"),
    red("red", "红方"),
    white("white", "白方"),
    black("black", "黑方"),
    green("green", "绿方"),
    purple("purple", "紫方"),
    yellow("yellow", "黄方"),
    gray("gray", "灰方"),
    orange("orange", "橙方");

    FormationEnum(String code, String msg) {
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


    public static String getFormationEnumByCode(String code) {
        for (FormationEnum value : FormationEnum.values()) {
            if (value.code.equals(code)) {
                return value.msg;
            }
        }
        return null;
    }

    public static String getFormationEnumByMsg(String msg) {
        for (FormationEnum value : FormationEnum.values()) {
            if (value.msg.equals(msg)) {
                return value.code;
            }
        }
        return null;
    }
}
