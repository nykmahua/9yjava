package com.vire.code.base.enums;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/10 14:06
 */
public enum UserLimitEnum {
    NO_LIMIT(0, "无限制"),
    TEN(1, "10"),
    THIRTY(2, "30"),
    FIFTY(3, "50"),
    ONE_HUNDRED(4, "100"),
    THREE_HUNDRED(5, "300"),
    FIVE_HUNDRED(6, "500"),
    ONE_THOUSAND(7, "1000");
    private int num;
    private String code;

    public int getNum() {
        return num;
    }

    public String getCode() {
        return code;
    }

    UserLimitEnum(int num, String code) {
        this.num = num;
        this.code = code;
    }

    public static Integer getNum(String code) {
        for (UserLimitEnum applicationEnum : values()) {
            if (applicationEnum.getCode().equals(code)) {
                return applicationEnum.getNum();
            }
        }
        return null;
    }

    public static String getCode(int num) {
        for (UserLimitEnum applicationEnum : values()) {
            if (applicationEnum.getNum() == num) {
                return applicationEnum.getCode();
            }
        }
        return null;
    }
}
