package com.vire.code.scenario.module.utils;


import java.util.HashMap;
import java.util.Map;

/**
 * @author liaojc
 * @date 2024/3/27 17:43
 */
public class EnumUtils {

    public static Map<Object, Object> getEnums(Class<?> clazz) {
        Map<Object, Object> map = new HashMap<>();
        try {
            Object[] objects = (Object[]) clazz.getMethod("values").invoke(clazz);
            for (Object obj : objects) {
                map.put(obj.getClass().getMethod("getCode").invoke(obj), obj.getClass().getMethod("getMsg").invoke(obj));
            }
        } catch (Exception e) {
            return map;
        }

        return map;
    }
}
