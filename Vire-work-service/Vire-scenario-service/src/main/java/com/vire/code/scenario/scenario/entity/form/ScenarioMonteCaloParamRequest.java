package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.util.List;

@Data
public class ScenarioMonteCaloParamRequest {

    private String scenarioEditId;

    private Boolean isMonteCarlo;

    private Integer initialRunNumber;

    private Integer finalRunNumber;

    private Integer runNumberIncrement;

    private Integer randomSeedType;

    private Integer randomSeedGenerator;

    private Integer randomSeed;

    private List<Integer> randomSeeds;
}
