package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 区域类型枚举
 */

@Getter
@AllArgsConstructor
public enum AreaPlanTypeEnum {

    CYLINDER("circular","圆柱体","circular"),
    CYLINDROID("ellipse","椭圆柱体","elliptical"),
    POLYHEDRON("polygon","多边体","polygonal"),
    GRID("grid","网格","polygonal")

    ;

    private final String code;

    private final String desc;

    private final String script;

    public static String getScriptByCode(String code) {
        for (AreaPlanTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value.getScript();
            }
        }
        return null;
    }
}
