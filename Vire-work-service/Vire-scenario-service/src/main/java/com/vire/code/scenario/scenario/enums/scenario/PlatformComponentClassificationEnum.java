package com.vire.code.scenario.scenario.enums.scenario;

import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 平台组件脚本
 */

@Getter
@AllArgsConstructor
public enum PlatformComponentClassificationEnum {

    SENSOR("传感器","sensor"),
    COMMUNICATION("通信",""),
    WEAPON("",""),
    PROCESSOR("",""),
    MOVEMENT("",""),
    FUEL("","")

    ;

    private final String componentClassificationName;

    private final String componentScriptName;

    public static String getComponentScriptName(String componentClassificationName) {
        for (PlatformComponentClassificationEnum value : values()) {
            if (value.getComponentClassificationName().equals(componentClassificationName)) {
                return value.getComponentScriptName();
            }
        }
        throw new ServiceException("组件脚本名称未找到,请联系管理员");
    }
}
