package com.vire.code.base.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Collection;
import java.util.Objects;
import java.util.function.Function;

/**
 * 时间占比工具类
 *
 * @author xk
 * @create 2026/03/04 18:02
 */
public class RatioCalculateUtil {

    // 保留小数位数
    private static final int SCALE = 4;

    public static <T> BigDecimal calculateCurrentMonthRatio(Collection<T> dataList, Function<T, LocalDateTime> timeExtractor) {
        if (CollUtils.isEmpty(dataList)) {
            return BigDecimal.ZERO;
        }
        // 2.获取当前年份和月份
        LocalDateTime now = LocalDateTime.now();
        int currentYear = now.getYear();
        Month currentMonth = now.getMonth();

        // 3.统计总数和本月数
        long totalCount = dataList.size();
        long currentMonthCount = dataList.stream()
                .map(timeExtractor)
                .filter(Objects::nonNull)
                .filter(time -> time.getYear() == currentYear && time.getMonth() == currentMonth)
                .count();

        if (totalCount == 0) {
            return BigDecimal.ZERO;
        }
        // 计算占比
        return new BigDecimal(currentMonthCount).divide(new BigDecimal(totalCount), SCALE, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
    }
}
