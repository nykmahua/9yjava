package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.util.NumberUtil;

import java.math.BigDecimal;

public class NumberUtils extends NumberUtil {

    public static String formatDecimal(BigDecimal bigDecimal) {
        return bigDecimal.stripTrailingZeros().toPlainString();
    }
}
