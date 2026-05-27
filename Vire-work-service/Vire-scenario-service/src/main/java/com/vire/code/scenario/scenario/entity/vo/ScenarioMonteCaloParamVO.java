package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@ApiModel(value = "蒙特卡路参数实体类")
@Data
public class ScenarioMonteCaloParamVO {

    private Boolean isMonteCarlo;

    private Integer initialRunNumber;

    private Integer finalRunNumber;

    private Integer runNumberIncrement;

    private Integer randomSeedType;

    private Integer randomSeedGenerator;

    private Integer randomSeed;

    private List<Integer> randomSeeds = new ArrayList<>();

}
