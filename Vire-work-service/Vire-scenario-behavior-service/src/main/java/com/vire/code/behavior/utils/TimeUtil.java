package com.vire.code.behavior.utils;

import cn.hutool.core.date.DateUnit;
import org.apache.commons.lang3.StringUtils;

public class TimeUtil {


    /**
     * 时间偏移量，单位秒，T+.1.1.1 格式转为正常的秒数
     *
     * @return
     */
    public static Integer convertTTimeToOffset(String offsetStr) {

        Long offset = 0L;

        if (StringUtils.isBlank(offsetStr)) return offset.intValue();


        String[] timeIndexArr = offsetStr.split("\\.");
        String T = timeIndexArr[0];
        Integer day = Integer.parseInt(timeIndexArr[1]);
        Integer hour = Integer.parseInt(timeIndexArr[2]);
        Integer min = Integer.parseInt(timeIndexArr[3]);
        Integer second = Integer.parseInt(timeIndexArr[4]);

        long dayOffset = DateUnit.DAY.getMillis() * day / 1000;
        long hourOffset = DateUnit.HOUR.getMillis() * hour / 1000;
        long minOffset = DateUnit.MINUTE.getMillis() * min / 1000;
        offset = dayOffset + hourOffset + minOffset + second;

        return offset.intValue();

    }
}
