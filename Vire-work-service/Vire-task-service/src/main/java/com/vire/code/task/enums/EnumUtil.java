package com.vire.code.task.enums;

import com.vire.code.base.enums.BaseEnum;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 9:34
 */
public class EnumUtil {

    public static <T extends BaseEnum> T getEnum(Class<T> tClass, int code) {
        T[] enumConstants = tClass.getEnumConstants();
        for (T baseEnum : enumConstants) {
            int code1 = baseEnum.getCode();
            if (code1 == code) {
                return baseEnum;
            }
        }
        return null;
    }
}
