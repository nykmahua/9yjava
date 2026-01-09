package com.vire.code.scenario.core.utils;

import cn.hutool.core.util.NumberUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumberUtils extends NumberUtil {

    /**
     * 超过指定位数四舍五入，未超过保留原数，最后去尾零
     * @param num 原始数
     * @return
     */
    public static String processDecimalScaleFive(BigDecimal num) {
        return processDecimal(num,5);
    }

    /**
     * 超过指定位数四舍五入，未超过保留原数，最后去尾零
     * @param num 原始数
     * @param scale 保留几位小数
     * @return
     */
    public static String processDecimal(BigDecimal num,int scale) {
        BigDecimal processNum = roundDecimals(num, scale);
        return processNum.stripTrailingZeros().toPlainString();
    }

    public static BigDecimal roundToFiveDecimals(BigDecimal num) {
        return roundDecimals(num,5);
    }

    /**
     * 四舍五入
     * @param num
     * @param scale
     * @return
     */
    public static BigDecimal roundDecimals(BigDecimal num,int scale) {
        if (num == null) {
            return new BigDecimal("0");
        }
        BigDecimal processNum;
        int numScale = num.scale();
        if (numScale > scale) {
            processNum = num.setScale(scale, RoundingMode.HALF_UP);
        } else {
            processNum = num;
        }
        return processNum;
    }

    /**
     * 跟零进行比较，如果数字比 0 大，返回 true，否则返回 false
     * @param num1 数字
     * @return
     */
    public static boolean compareToZero(BigDecimal num1) {
        return num1.compareTo(new BigDecimal(0)) > 0;
    }
}
