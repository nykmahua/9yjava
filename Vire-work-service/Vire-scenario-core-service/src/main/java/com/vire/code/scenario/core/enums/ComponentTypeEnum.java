package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ComponentTypeEnum {

    MOVER("运动","推进器","mover"),
    SENSOR("传感器","传感器","sensor"),
    COMM("通信设备","通信设备","comms"),
    WEAPON("武器","武器","weapons"),
    PROCESSOR("处理器","处理器","processor"),
    FUEL("燃油","燃油","fuel")
    ;

    private final String sourceName;

    private final String destName;

    private final String code;

    public static String getDestName(String sourceName) {
        for (ComponentTypeEnum value : values()) {
            if (value.getSourceName().equals(sourceName)) {
                return value.getDestName();
            }
        }
        return sourceName;
    }

    public static String getComponentName(String sourceName,String componentName) {
        if (MOVER.getSourceName().equals(sourceName)) {
            return "mover";
        } else {
            return componentName;
        }
    }

    public static String getCode(String sourceName) {
        for (ComponentTypeEnum value : values()) {
            if (value.getSourceName().equals(sourceName)) {
                return value.getCode();
            }
        }
        return "other";
    }
}
