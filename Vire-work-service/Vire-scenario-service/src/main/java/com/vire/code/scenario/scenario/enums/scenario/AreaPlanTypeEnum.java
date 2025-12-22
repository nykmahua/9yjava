package com.vire.code.scenario.scenario.enums.scenario;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 区域类型枚举
 */

@Getter
@AllArgsConstructor
public enum AreaPlanTypeEnum {

    CYLINDER("circular","圆柱体","circular"),
    CYLINDROID("ellipse","椭圆柱体","ellipse"),
    POLYHEDRON("polygon","多边体","polygonal"),
    GRID("grid","网格","")

    ;

    private final String code;

    private final String desc;

    private final String script;
}
