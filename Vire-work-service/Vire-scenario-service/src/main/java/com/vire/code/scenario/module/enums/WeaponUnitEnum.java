package com.vire.code.scenario.module.enums;

/**
 * @author liaojc
 * @date 2024/4/3 15:35
 */
public enum WeaponUnitEnum {

    MEI("枚");

    WeaponUnitEnum(String code) {
        this.code = code;
    }

    private final String code;

    public String getCode() {
        return code;
    }

}
