package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ScenarioCommandEnum {

    SAVE_SCENARIO("save-scenario","保存想定"),
    SAVE_PLATFORM("save-platform","保存平台"),
    SAVE_AREA("save-area","保存区域"),
    SAVE_ENVIRONMENT("save-environment","保存环境"),
    SAVE_NETWORK("save-network","保存网络"),
    SAVE_COMMAND_CHAIN("save-command-chain","保存指挥链"),
    ;

    private final String command;

    private final String description;
}
