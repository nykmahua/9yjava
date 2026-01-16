package com.vire.code.scenario.core.enums;

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.utils.StrUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 参数类型枚举
 */

@Getter
@AllArgsConstructor
public enum ProcessorParamEnum {

    TAKE_OFF_INTERVAL("起飞间隔时间","take_off_interval"),
    TAKE_OFF_PLATFORM_TYPE("起飞飞机类型","take_off_platform_type"),
    NUM("数量","num"),

    ;

    private final String paramDescription;

    private final String paramName;

    public static String getParamName(String paramDescription) {
        for (ProcessorParamEnum value : values()) {
            if (value.getParamDescription().equals(paramDescription)) {
                return value.getParamName();
            }
        }
        throw new ServiceException("未找到参数名称,请联系管理员");
    }

    public static String convertScriptParam(String script,String paramName,String value) {
        if (StrUtils.isBlank(script)) {
            return script;
        }
        return script.replace("$" + paramName + "$",value);
    }
}
