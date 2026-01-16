package com.vire.code.scenario.plugin.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PluginMarketTypeEnum {

    SCENARIO("scenario","想定编辑工具"),
    SIMULATION_RUN("simulation_run","仿真运行工具"),
    SIMULATION_PLAYBACK("simulation_playback","仿真回放工具"),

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
}
