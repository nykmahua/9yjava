package com.vire.code.base.utils;

import cn.hutool.core.util.StrUtil;
import com.vire.code.exception.ServiceException;

import java.util.regex.Pattern;

public class StrUtils extends StrUtil {

    public static String CHINESE_REGEX = "[\\u4e00-\\u9fa5]";

    public static String[] splitValidate(String str, String splitStr, int size) {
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
            sb.append(" ");
        }
        return sb.toString();
    }

    /**
     * 字符串的数组转换为逗号分割
     *
     * @param str 字符串
     * @return 逗号分割字符
     */
    public static String strArrayConvertCommaSymbol(String str) {
        String content = str.replaceAll("^\\[|\\]$", "");
        String noQuotes = content.replace("\"", "");
        return noQuotes.replaceAll(",\\s+", ",");
    }


    public static boolean hasChinese(String text) {
        if (isBlank(text)) {
            return false;
        }
        return Pattern.compile(CHINESE_REGEX).matcher(text).find();
    }
}
