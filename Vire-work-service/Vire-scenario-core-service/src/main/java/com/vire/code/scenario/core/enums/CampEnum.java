package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 阵营
 */

@Getter
@AllArgsConstructor
public enum CampEnum {

    BLUE("blue","蓝方"),
    RED("red","红方"),
    GREEN("green","绿方"),
    PURPLE("purple","紫方"),
    YELLOW("yellow","黄方"),
    GRAY("gray","灰方"),
    ORANGE("orange","橙方"),
    ;

    private final String camp;

    private final String campName;

    public static String getCamp(String campName) {
        for (CampEnum value : values()) {
            if (value.getCampName().equals(campName)) {
                return value.getCamp();
            }
        }
        return null;
    }
}
