package com.vire.code.scenario.scenario.enums;

/**
 * @author liaojc
 * @date 2024/4/2 10:19
 */
public enum WeaponQuantityEnum {
    QUANT("quantity", "武器数量");

    WeaponQuantityEnum(String code, String msg) {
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
