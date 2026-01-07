package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 兵力编成枚举
 */
@Getter
@AllArgsConstructor
public enum ForceCompositionTypeEnum {

    COMPOSITION("GROUP","编组"),
    PLATFORM_TYPE("TROOP","装备");

    private final String code;

    private final String description;

    public static String getDescription(String code) {
        for (ForceCompositionTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value.getDescription();
            }
        }
        return null;
    }
}
