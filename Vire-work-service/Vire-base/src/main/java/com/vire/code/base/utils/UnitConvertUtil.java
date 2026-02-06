package com.vire.code.base.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 单位转换工具
 * @author xk
 * @create 2026/2/6 12:08
 */
public class UnitConvertUtil {

    // 1英尺 = 0.3048米 固定换算系数
    private static final double FT_TO_M_RATIO = 0.3048;

    private static final BigDecimal FT_TO_M_RATIO_BIGDECIMAL = new BigDecimal("0.3048");

    public static final int DEFAULT_SCALE = 4;

    public static final RoundingMode DEFAULT_ROUND_MODE = RoundingMode.HALF_UP;

    /**
     * 英尺转米
     * @param feet 英尺数值
     * @return 米数值
     */
    public static double feetToMeter(double feet) {
        return feet * FT_TO_M_RATIO;
    }

    /**
     * 米转英尺
     * @param meter 米数值
     * @return 英尺数值
     */
    public static double meterToFeet(double meter) {
        return meter / FT_TO_M_RATIO;
    }

    /**
     * 英尺转米
     * @param feet 英尺数值
     * @return 米数值
     */
    public static BigDecimal feetToMeter(BigDecimal feet) {
        if (feet == null) {
            return BigDecimal.ZERO;
        }
        return feet.multiply(FT_TO_M_RATIO_BIGDECIMAL)
                .setScale(DEFAULT_SCALE,DEFAULT_ROUND_MODE);
    }

    /**
     * 米转英尺
     * @param meter 米数值
     * @return 英尺数值
     */
    public static BigDecimal meterToFeet(BigDecimal meter) {
        if (meter == null) {
            return BigDecimal.ZERO;
        }
        return meter.divide(FT_TO_M_RATIO_BIGDECIMAL,DEFAULT_SCALE,DEFAULT_ROUND_MODE);
    }


}
