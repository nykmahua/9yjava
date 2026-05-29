package com.vire.code.scenario.scenario.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ReplayRecordTypeEnum {

    SIMULATION_RUN(1,"普通仿真运行回放文件"),
    MONTE_CARLO(3,"蒙特卡洛仿真运行回放文件"),

    ;

    private final Integer type;
    private final String description;
}
