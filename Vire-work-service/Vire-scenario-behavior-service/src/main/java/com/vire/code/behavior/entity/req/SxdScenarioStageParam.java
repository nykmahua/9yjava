package com.vire.code.behavior.entity.req;

import lombok.Data;

import java.util.List;

@Data
public class SxdScenarioStageParam {

    //阶段转换条件
    private String changeCondition;

    //t0结束时间
    private String endTimeT0;

    //主键
    private String id;

    //想定id
    private String scenarioId;

    //作战结束时间
    private String stageEndTime;

    //阶段名称
    private String stageName;

    //作战范围
    private String stageRange;

    //作战初始时间
    private String stageStartTime;

    //阶段目标
    private String stageTarget;

    //t0开始时间
    private String startTimeT0;

    //组织集合
    private List<SxdOrganizationParam> organizationList;

    //任务集合
    private List<SxdScenarioTaskParam> taskList;
}
