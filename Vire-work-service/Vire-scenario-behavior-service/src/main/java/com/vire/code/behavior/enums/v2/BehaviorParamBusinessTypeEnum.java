package com.vire.code.behavior.enums.v2;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BehaviorParamBusinessTypeEnum {

    BEHAVIOR("behavior"),
    NODE_LINK("node_link"),
    NODE("node"),
    NORMAL_SCRIPT("normal_script")

    ;

    private final String businessType;
}
