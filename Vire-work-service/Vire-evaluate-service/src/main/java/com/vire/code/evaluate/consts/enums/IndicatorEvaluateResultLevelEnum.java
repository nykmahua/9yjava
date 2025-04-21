package com.vire.code.evaluate.consts.enums;

/**
 * <p>
 * 指标评估结果等级
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/24 17:29
 */
public enum IndicatorEvaluateResultLevelEnum {
    EXCELLENT("优秀", 0),
    GOOD("良好", 1),
    QUALIFIED("合格", 2),
    UNQUALIFIED("不合格", 3);

    private final String name;
    private final int value;

    IndicatorEvaluateResultLevelEnum(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public static IndicatorEvaluateResultLevelEnum valueOf(int value) {
        return values()[value];
    }

    public String getName() {
        return name;
    }

    public int getValue() {
        return value;
    }
}
