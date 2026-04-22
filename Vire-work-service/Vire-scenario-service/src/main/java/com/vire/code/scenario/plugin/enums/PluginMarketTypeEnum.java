package com.vire.code.scenario.plugin.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PluginMarketTypeEnum {

    SCENARIO("scenario","想定编辑工具"),
    SIMULATION_RUN("simulation_run","仿真运行工具"),
    SIMULATION_PLAYBACK("simulation_playback","仿真回放工具"),
    MODEL("model","模型管理工具"),
    EFFICIENCY_EVALUATION("efficiency_evaluation","效能评估工具"),
    EXPERIMENTAL_DESIGN("experimental_design","实验设计工具"),
    BEHAVIOR("behavior","行为编辑工具"),

    ;

    private final String pluginType;

    private final String pluginTypeDescription;

    public static String getDescriptionByPluginType(String pluginType) {
        for (PluginMarketTypeEnum value : values()) {
            if (value.getPluginType().equals(pluginType)) {
                return value.getPluginTypeDescription();
            }
        }
        return null;
    }

    public static Boolean isVisibleUnInstall(String pluginType) {
        if (SCENARIO.getPluginType().equals(pluginType) ||
                SIMULATION_RUN.getPluginType().equals(pluginType) ||
                SIMULATION_PLAYBACK.getPluginType().equals(pluginType)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }
}
