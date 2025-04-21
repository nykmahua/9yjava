package com.vire.code.base.enums;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:19
 */
public enum TaskTypeEnum implements BaseEnum<TaskTypeEnum> {

    SIMULATION(0, "大样本试验仿真任务"),
    WAR_LOCK(1, "人在回路仿真任务"),

    // 以下两者，暂不纳入节点列表范围
    QUICK_SIMULATION(2, "快速仿真任务"),
    SCENARIO_EDIT(3, "想定编辑任务"),

    ;
    private int code;
    private String message;

    TaskTypeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public static boolean noType(int code) {
        return SIMULATION.getCode() == code;
    }

    public static boolean needAutoFillPercent(int code) {
        return SIMULATION.getCode() == code || QUICK_SIMULATION.getCode() == code;
    }
}
