package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.util.StrUtil;
import com.vire.code.exception.ServiceException;

public class StrUtils extends StrUtil {

    public static String[] splitValidate(String str,String splitStr,int size) {
        String[] split = str.split(splitStr);
        if (split.length != size) {
            throw new ServiceException("字符串切分异常");
        }
        return split;
    }
}
