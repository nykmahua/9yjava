package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

@Data
public class CombatVO {

    private String startTime;

    private String endTime;

    private String attacker;

    private String target;

    private String intendedTarget;

    private String weapon;

    private String trackId;

    private String inaccurateDistance;

    private String result;

    private String extResult;

}
