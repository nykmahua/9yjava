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

    SENSOR("传感器","sensor","","WSF_GEOMETRIC_SENSOR"),
    COMMUNICATION("通信设备","comm","通信","WSF_RADIO_TRANSCEIVER"),
    WEAPON("武器","weapon","","WSF_EXPLICIT_WEAPON"),
    PROCESSOR("处理器","processor","","WSF_QUANTUM_TASKER_PROCESSOR"),
    MOVEMENT("推进器","mover","","WSF_AIR_MOVER"),
    FUEL("燃油","fuel","","")

    ;


    private final String componentClassificationName;

    private final String componentScriptName;

    private final String componentType;

    private final String baseScript;

    public static String getComponentScriptName(String componentClassificationName) {
        for (PlatformComponentClassificationEnum value : values()) {
            if (value.getComponentClassificationName().equals(componentClassificationName)) {
                return value.getComponentScriptName();
            }
        }
        return "comm";
//        throw new ServiceException("组件脚本名称未找到,请联系管理员");
    }

    public static String getComponentType(String componentClassificationName) {
        if (componentClassificationName.equals(COMMUNICATION.getComponentClassificationName())) {
            return COMMUNICATION.getComponentType();
        }
        return componentClassificationName;
    }

    public static String getBaseScript(String componentClassificationName) {
        for (PlatformComponentClassificationEnum value : values()) {
            if (value.getComponentClassificationName().equals(componentClassificationName)) {
                return value.getBaseScript();
            }
        }
        throw new ServiceException("组件脚本名称未找到,请联系管理员");
    }
}
