package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ComponentTypeEnum {

    MOVER("运动","推进器"),

    ;

    private final String sourceName;

    private final String destName;

    public static String getDestName(String sourceName) {
        if (MOVER.getSourceName().equals(sourceName)) {
            return MOVER.getDestName();
        } else {
            return sourceName;
        }
    }

    public static String getComponentName(String sourceName,String componentName) {
        if (MOVER.getSourceName().equals(sourceName)) {
            return "mover";
        } else {
            return componentName;
        }
    }
}
