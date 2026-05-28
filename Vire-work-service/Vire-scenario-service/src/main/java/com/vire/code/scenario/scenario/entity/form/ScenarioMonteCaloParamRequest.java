package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ScenarioMonteCaloParamRequest {

    @ApiModelProperty(value = "想定编辑ID")
    private String scenarioEditId;

    @ApiModelProperty(value = "是否蒙特卡洛")
    private Boolean isMonteCarlo;

    @ApiModelProperty(value = "起始轮次")
    private Integer initialRunNumber;

    @ApiModelProperty(value = "结束轮次")
    private Integer finalRunNumber;

    @ApiModelProperty(value = "轮次步长")
    private Integer runNumberIncrement;

    @ApiModelProperty(value = "随机种子类型")
    private Integer randomSeedType;

    @ApiModelProperty(value = "自动生成种子序列值")
    private Integer randomSeedGenerator;

    @ApiModelProperty(value = "固定随机种子")
    private Integer randomSeed;

    @ApiModelProperty(value = "种子列表")
    private List<Integer> randomSeeds;
}
