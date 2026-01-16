package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 路径类型枚举
 */
@Getter
@AllArgsConstructor
public enum RouteTypeEnum {

    FIGURE_EIGHT_TRAJECTORY("8字形轨迹"),
    RUNWAY_SHAPED_TRAJECTORY("跑道形轨迹"),
    ;

    private final String routeType;


}
