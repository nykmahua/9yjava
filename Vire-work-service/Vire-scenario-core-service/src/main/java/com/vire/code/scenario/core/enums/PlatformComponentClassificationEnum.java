package com.vire.code.scenario.core.enums;

import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 平台组件脚本
 */

@Getter
@AllArgsConstructor
public enum PlatformComponentClassificationEnum {

    SENSOR("传感器","sensor",""),
    COMMUNICATION("通信设备","comm","通信"),
    WEAPON("武器","weapon",""),
    PROCESSOR("处理器","processor",""),
    MOVEMENT("推进器","mover",""),
    FUEL("燃油","fuel","")

    ;

    private final String componentClassificationName;

    private final String componentScriptName;

    private final String componentType;

    public static String getComponentScriptName(String componentClassificationName) {
        for (PlatformComponentClassificationEnum value : values()) {
            if (value.getComponentClassificationName().equals(componentClassificationName)) {
                return value.getComponentScriptName();
            }
        }
        throw new ServiceException("组件脚本名称未找到,请联系管理员");
    }

    public static String getComponentType(String componentClassificationName) {
        if (componentClassificationName.equals(COMMUNICATION.getComponentClassificationName())) {
            return COMMUNICATION.getComponentType();
        }
        return componentClassificationName;
    }
}
