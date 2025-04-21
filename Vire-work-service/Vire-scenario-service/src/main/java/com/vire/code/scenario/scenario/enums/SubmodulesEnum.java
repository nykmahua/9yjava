package com.vire.code.scenario.scenario.enums;

/**
 * @author liaojc
 * @date 2024/3/25 19:08
 */
public enum SubmodulesEnum {
    MOVER("mover", "运动组件", 292L),
    SENSOR("sensor", "传感器组件", 18L),
    PROCESSOR("processor", "处理器组件", 291L),
    WEAPON("weapon", "武器组件", 20L),
    COMM("comm", "通信组件", 19L),
    OTHER("other", "其他组件", 283L);

    SubmodulesEnum(String code, String msg, Long id) {
        this.code = code;
        this.msg = msg;
        this.id = id;
    }

    private final Long id;
    private final String code;
    private final String msg;

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public Long getId() {
        return id;
    }

    public static Long getSubmodulesEnum(String code) {
        for (SubmodulesEnum value : SubmodulesEnum.values()) {
            if (value.code.equals(code)) {
                return value.id;
            }
        }
        return null;
    }
}
