package com.vire.code.scenario.module.enums;

/**
 * @author liaojc
 * @date 2024/3/25 19:08
 */
public enum SubmodulesEnum {
    MOVER("mover", "实体模型.平台组件模型.运动组件", 292L),
    SENSOR("sensor", "实体模型.平台组件模型.传感器组件", 18L),
    PROCESSOR("processor", "实体模型.平台组件模型.处理器组件", 291L),
    WEAPON("weapon", "实体模型.平台组件模型.武器组件", 20L),
    COMM("comm", "实体模型.平台组件模型.通信组件", 19L),
    OTHER("other", "实体模型.平台组件模型.其他组件", 283L);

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

    public static String getSubmodulesEnumName(String code) {
        for (SubmodulesEnum value : SubmodulesEnum.values()) {
            if (value.code.equals(code)) {
                return value.msg;
            }
        }
        return null;
    }
}
