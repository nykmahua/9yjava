package com.vire.code.behavior.entity.req;

import lombok.Data;

import java.util.List;

@Data
public class SxdScenarioSupplementParam {

    //目标
    private List<SxdScenarioTargetParam> targetList;

    //
    private List<SxdScenarioFightTroubleParam> fightTroubleList;

    //
    private List<SxdScenarioTacticParam> tacticList;
}
