package com.vire.code.asset.center.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EnvironmentTypeEnum {

    CYLINDER("cylinder","圆柱体"),
    SPHERE("sphere","球形"),

    ;

    private final String environmentType;

    private final String description;
}
