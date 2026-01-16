package com.vire.code.scenario.core.utils;

import cn.hutool.core.util.StrUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;

public class StrUtils extends StrUtil {

    public static String[] splitValidate(String str,String splitStr,int size) {
        String[] split = str.split(splitStr);
        if (split.length != size) {
            throw new ServiceException("字符串切分异常");
        }
        return split;
    }

    public static int firstValidCharIndex(String s) {
        if (s == null) {
            return -1;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isWhitespace(s.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    public static int lastValidCharIndex(String s) {
        if (s == null) {
            return -1;
        }
        for (int i = s.length() - 1; i >= 0; i--) {
            if (!Character.isWhitespace(s.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    public static String getBlank(int num) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < num; i++) {
            sb.append(CommConstants.BLANK_SPACE);
        }
        return sb.toString();
    }
}
