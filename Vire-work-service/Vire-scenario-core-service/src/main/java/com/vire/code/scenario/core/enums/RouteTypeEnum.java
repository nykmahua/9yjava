package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 路径类型枚举
 */
@Getter
@AllArgsConstructor
public enum RouteTypeEnum {

    ORDINARY_TRAJECTORY("普通轨迹"),
    FIGURE_EIGHT_TRAJECTORY("8字形轨迹"),
    RUNWAY_SHAPED_TRAJECTORY("跑道形轨迹"),
    CIRCULAR_TRACE("圆形轨迹"),
//    RECTANGULAR_TRAJECTORY("矩形轨迹")
    ;

    private final String routeType;

    public static boolean contains(String routeType) {
        List<String> list = Arrays.stream(values()).map(RouteTypeEnum::getRouteType).collect(Collectors.toList());
        return list.contains(routeType);
    }


}
