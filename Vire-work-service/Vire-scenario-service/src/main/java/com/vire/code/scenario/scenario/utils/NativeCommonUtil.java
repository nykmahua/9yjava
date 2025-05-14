package com.vire.code.scenario.scenario.utils;

import dm.jdbc.util.StringUtil;

/**
 * @author limeijin@vire.cn
 * @since 2025/3/20 15:58
 */
public class NativeCommonUtil {
    public static String nativeTypeConvert(String type) {
        if (StringUtil.isEmpty(type)) {
            return "";
        }
        switch (type) {
            case "self_Bool":
                return "bool";
            default:
                return type;
        }
    }

}
