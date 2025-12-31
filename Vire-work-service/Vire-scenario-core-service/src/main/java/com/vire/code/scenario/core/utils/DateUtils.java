package com.vire.code.scenario.core.utils;

import cn.hutool.core.date.DateUtil;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

public class DateUtils extends DateUtil {

    public static String getMonthDisplayName(Integer month) {
        return Month.of(month)
                .getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
    }
}
