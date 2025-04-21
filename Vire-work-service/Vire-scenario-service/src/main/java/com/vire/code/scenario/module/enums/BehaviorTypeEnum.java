package com.vire.code.scenario.module.enums;

/**
 * @author liaojc
 * @date 2024/3/25 19:08
 */
public enum BehaviorTypeEnum {
    TREE_ROOT("0", "root"),
    BEHAVIOR("1", "behavior_node"),

    PARALLEL("2", "parallel"),
    PRIORITY_SELECTOR("3", "priority_selector"),

    SEQUENCE("4", "sequence"),
    SEQUENCE_WITH_MEMORY("5", "sequence_with_memory"),

    SELECTOR("6", "selector"),
    SELECTOR_WITH_MEMORY("7", "selector_with_memory"),

    WEIGHTED_RANDOM("8", "weighted_random"),

    DECORATOR_INVERTER("9", "decorator inverter"),
    DECORATOR_NEGATOR("10", "decorator negator"),
    DECORATOR_SUCCEEDER("11", "decorator succeeder"),
    DECORATOR_REPEATER("12", "decorator repeater")
    ;

    BehaviorTypeEnum(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    private final String code;
    private final String msg;

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public static String getMsgByCode(String code) {
        for (BehaviorTypeEnum value : BehaviorTypeEnum.values()) {
            if (value.code.equals(code)) {
                return value.msg;
            }
        }
        return null;
    }
}
