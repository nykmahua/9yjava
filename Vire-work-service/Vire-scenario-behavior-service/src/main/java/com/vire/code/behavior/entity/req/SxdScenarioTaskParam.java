package com.vire.code.behavior.entity.req;

import lombok.Data;

@Data
public class SxdScenarioTaskParam {

    //任务终止条件
    private String endCondition;

    //任务结束时间
    private String endTime;

    //主键
    private String id;

    //实例兵力id
    private String platformId;

    //实例兵力名称
    private String platformName;

    //想定id
//    private String scenarioId;

    //阶段ID
    private String stageId;

    //任务开始时间
    private String startTime;

    //任务描述
    private String taskDesc;

    //任务名称
    private String taskName;

}
