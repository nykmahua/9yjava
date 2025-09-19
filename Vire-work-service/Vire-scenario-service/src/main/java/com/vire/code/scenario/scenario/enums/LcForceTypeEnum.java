package com.vire.code.scenario.scenario.enums;

public enum LcForceTypeEnum {

    GROUP("GROUP", "编组"),
    SHAPE("SHAPE", "区域"),
    //RELEVANCE_TROOP("RELEVANCE_TROOP", "子编组"),
    TROOP("TROOP", "装备");

    LcForceTypeEnum(String code, String msg) {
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


    public static String getForceTypeEnumByCode(String code) {
        for (LcForceTypeEnum value : LcForceTypeEnum.values()) {
            if (value.code.equals(code)) {
                return value.msg;
            }
        }
        return null;
    }

    public static String getForceTypeEnumByMsg(String msg) {
        for (LcForceTypeEnum value : LcForceTypeEnum.values()) {
            if (value.msg.equals(msg)) {
                return value.code;
            }
        }
        return null;
    }
}
