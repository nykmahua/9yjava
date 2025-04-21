package com.vire.code.base.enums;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/10 14:06
 */
public enum DateLimitEnum {
    NO_LIMIT(0, "永久"),
    ONE_WEEK(1, "1周"),
    ONE_MONTH(2, "1月"),
    THREE_MONTH(3, "3月"),
    HALF_YEAR(4, "半年"),
    ONE_YEAR(5, "1年"),
    TWO_YEAR(6, "2年"),
    FIVE_YEAR(7, "5年");
    private int num;
    private String code;

    public int getNum() {
        return num;
    }

    public String getCode() {
        return code;
    }

    DateLimitEnum(int num, String code) {
        this.num = num;
        this.code = code;
    }

    public static Integer getNum(String code) {
        for (DateLimitEnum applicationEnum : values()) {
            if (applicationEnum.getCode().equals(code)) {
                return applicationEnum.getNum();
            }
        }
        return null;
    }

    public static DateLimitEnum of(int code) {
        for (DateLimitEnum applicationEnum : values()) {
            if (applicationEnum.getNum() == code) {
                return applicationEnum;
            }
        }
        return null;
    }

    public boolean isValid(Date date) {
        LocalDate activeDate = LocalDate.parse(new SimpleDateFormat("yyyy-MM-dd").format(date), DateTimeFormatter.ISO_LOCAL_DATE);
        switch (this) {
            case NO_LIMIT:
                return true;
            case ONE_WEEK:
                return activeDate.plusWeeks(1L).compareTo(LocalDate.now()) >= 0;
            case ONE_MONTH:
                return activeDate.plusMonths(1L).compareTo(LocalDate.now()) >= 0;
            case THREE_MONTH:
                return activeDate.plusMonths(3L).compareTo(LocalDate.now()) >= 0;
            case HALF_YEAR:
                return activeDate.plusMonths(6L).compareTo(LocalDate.now()) >= 0;
            case ONE_YEAR:
                return activeDate.plusYears(1L).compareTo(LocalDate.now()) >= 0;
            case TWO_YEAR:
                return activeDate.plusYears(2L).compareTo(LocalDate.now()) >= 0;
            case FIVE_YEAR:
                return activeDate.plusYears(5L).compareTo(LocalDate.now()) >= 0;
        }
        return false;
    }
}
