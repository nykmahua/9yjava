package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 版本业务类型枚举
 */

@Getter
@AllArgsConstructor
public enum VersionBusinessTypeEnum {

    SCENARIO("SCENARIO"),

    ;

    private final String businessType;
}
