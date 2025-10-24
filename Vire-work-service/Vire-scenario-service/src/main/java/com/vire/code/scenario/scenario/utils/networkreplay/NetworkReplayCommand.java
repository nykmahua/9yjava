package com.vire.code.scenario.scenario.utils.networkreplay;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NetworkReplayCommand {

    @ApiModelProperty(value = "指令(START: 开始, PAUSE: 暂停, STOP: 停止, RESET: 重置, CHANGE_SPEED: 改变倍速")
    private Command command;

    @ApiModelProperty(value = "回放速度")
    private double speed;

    enum Command {
        START,
        PAUSE,
        STOP,
        RESET,
        CHANGE_SPEED
    }
}
