package com.vire.code.scenario.scenario.enums.scenario;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 区域类型枚举
 */

@Getter
@AllArgsConstructor
public enum AreaPlanTypeEnum {

    CYLINDER("cylinder","圆柱体",""),
    CYLINDROID("cylindroid","椭圆柱体",""),
    POLYHEDRON("polyhedron","多变体",""),
    GRID("grid","网格","")

    ;

    private final String code;

    private final String desc;

    private final String script;
}
