package com.vire.code.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OperatorTypeEnum {

    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    ;

    private final String operator;
}
