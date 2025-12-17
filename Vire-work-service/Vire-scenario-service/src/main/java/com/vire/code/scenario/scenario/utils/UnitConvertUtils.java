package com.vire.code.scenario.scenario.utils;


import com.vire.code.exception.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;

public class UnitConvertUtils {

    @Getter
    @AllArgsConstructor
    public enum AltitudeEnum {

        METERS("meters","m"),

        ;

        private final String code;
        private final String value;

        public static String getValue(String code) {
            for (AltitudeEnum value : values()) {
                if (value.getCode().equals(code)) {
                    return value.getValue();
                }
            }
            throw new ServiceException("单位不存在,请联系管理员添加后再次尝试");
        }
    }
}
