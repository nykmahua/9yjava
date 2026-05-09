package com.vire.code.behavior.enums.v2;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BehaviorParamBusinessTypeEnum {

    BEHAVIOR("behavior"),
    NODE_LINK("node_link"),
    NODE("node"),

    ;

    private final String businessType;
}
