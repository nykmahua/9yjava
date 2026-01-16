package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 参数类型枚举
 */

@Getter
@AllArgsConstructor
public enum BehaviorParamEnum {

    TAKE_OFF_INTERVAL("起飞间隔时间","time_of_take_off"),
    TAKE_OFF_PLATFORM_TYPE("起飞飞机类型","plat_type_num"),
    NUM("数量","num"),

    ;

    private final String paramDescription;

    private final String paramName;
}
