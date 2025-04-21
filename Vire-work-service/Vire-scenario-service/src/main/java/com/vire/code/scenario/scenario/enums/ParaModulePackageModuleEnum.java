package com.vire.code.scenario.scenario.enums;

/**
 * para模型类型枚举
 *
 * @author liaojc
 * @date 2024/3/27 16:49
 */
public enum ParaModulePackageModuleEnum {
    MODELING_MODEL("Modeling_Model", "模版模型"),
    SIMULATION_MODEL("Simulation_Model", "实例模型");

    ParaModulePackageModuleEnum(String code, String msg) {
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
}
