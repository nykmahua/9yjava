package com.vire.code.behavior.enums.v2;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum BehaviorTypeV2Enum {

    BEHAVIOR("behavior","行为"),
    ;

    private String code;
    private String info;
}
