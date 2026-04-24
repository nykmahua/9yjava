package com.vire.code.asset.center.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

public class GridLocatorUtil {


    // 网格步长 0.25°（你的数据固定间隔）
    private static final BigDecimal STEP = new BigDecimal("0.25");

    // 你提供的所有标准高度列表（固定值）
    private static final List<Integer> STD_HEIGHTS = Arrays.asList(
            0, 250, 500, 750, 1000, 1250, 1500, 1750, 2000, 2250, 2500,
            3000, 3500, 4200, 4900, 5500, 6000, 6700, 7400, 9000, 10400,
            11000, 12000, 13000, 14000, 15000, 16000, 18000, 20600, 23800,
            26500, 31000, 34000, 36500, 40000, 43000, 48000
    );

    /**
     * 输入用户高度(BigDecimal) → 返回最近的标准高度(BigDecimal)
     */
    public static BigDecimal findNearestHeight(BigDecimal inputHeight) {
        BigDecimal minDiff = new BigDecimal("999999999");
        BigDecimal nearest = BigDecimal.ZERO;

        for (int h : STD_HEIGHTS) {
            BigDecimal std = new BigDecimal(h);
            // 计算差值绝对值
            BigDecimal diff = inputHeight.subtract(std).abs();

            if (diff.compareTo(minDiff) < 0) {
                minDiff = diff;
                nearest = std;
            }
        }
        return nearest;
    }




    /**
     * 输入 经纬度(BigDecimal) → 返回最近的0.25°网格点
     * @param inputLon 用户输入经度
     * @param inputLat 用户输入纬度
     * @return [最近网格经度, 最近网格纬度]
     */
    public static BigDecimal[] findNearestGrid(BigDecimal inputLon, BigDecimal inputLat) {
        // 计算最近的经度网格点
        BigDecimal lon = inputLon.divide(STEP, RoundingMode.HALF_UP)
                .multiply(STEP)
                .stripTrailingZeros();

        // 计算最近的纬度网格点
        BigDecimal lat = inputLat.divide(STEP, RoundingMode.HALF_UP)
                .multiply(STEP)
                .stripTrailingZeros();

        return new BigDecimal[]{lon, lat};
    }



}
