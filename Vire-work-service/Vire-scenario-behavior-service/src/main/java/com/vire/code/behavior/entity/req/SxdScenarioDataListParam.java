package com.vire.code.behavior.entity.req;

import lombok.Data;

import java.util.List;

@Data
public class SxdScenarioDataListParam {

    //想定名称
    private String scenarioName;

    //作战目的
    private String warGoal;

    //作战起因
    private String warReason;

    //属方
    private List<SxdScenarioBeLongParam> belongList;

    //敌情情报
    private List<SxdEnemyNoticeParam> enemyNotice;

    //地图
    private List<SxdScenarioMapParam> map;

    //阶段
    private List<SxdScenarioStageParam> stageList;

    //?
    private SxdScenarioSupplementParam supplement;
}
