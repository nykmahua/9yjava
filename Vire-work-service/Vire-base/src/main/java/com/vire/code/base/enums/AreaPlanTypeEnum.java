package com.vire.code.base.enums;

import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 区域类型枚举
 */

@Getter
@AllArgsConstructor
public enum AreaPlanTypeEnum {

    CYLINDER("circular","圆柱体","circular","圆形"),
    CYLINDROID("ellipse","椭圆柱体","elliptical","椭圆形"),
    POLYHEDRON("polygon","多边体","polygonal","多边形"),
    GRID("grid","网格","polygonal","网格"),
    SPHERE("circular","球形","circular","球形"),

    ;

    private final String code;

    private final String desc;

    private final String script;

    private final String importType;

    public static String getScriptByCode(String code) {
        for (AreaPlanTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value.getScript();
            }
        }
        return null;
    }

    public static String getDesc(String code) {
        for (AreaPlanTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value.getDesc();
            }
        }
        return null;
    }

    public static String getCode(String importType) {
        for (AreaPlanTypeEnum value : values()) {
            if (value.getImportType().equals(importType)) {
                return value.getCode();
            }
        }
        return null;
    }

    public static String getCodeByDesc(String desc) {
        for (AreaPlanTypeEnum value : values()) {
            if (value.getDesc().equals(desc)) {
                return value.getCode();
            }
        }
        throw new ServiceException("不存在该区域类型");
    }
}
