package com.vire.code.behavior.enums.v2;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NodeTypeEnum {

    CONDITION("8","原子条件节点"),
    ACTION("9","原子动作节点"),

    ;

    private final String nodeType;
    private final String description;
}
