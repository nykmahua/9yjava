package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExternalLinkTypeEnum {

    COMMAND_CHAIN("command_chain","指挥链"),
    PLATFORM("platform","平台"),
    ASSIGN_IP("assign_ip","指定IP"),
    GROUP("group","组");

    private final String externalLinkType;

    private final String description;
}
