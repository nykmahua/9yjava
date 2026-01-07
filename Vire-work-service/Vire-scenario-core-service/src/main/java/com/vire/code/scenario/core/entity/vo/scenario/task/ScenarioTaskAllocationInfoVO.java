package com.vire.code.scenario.core.entity.vo.scenario.task;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioTaskAllocationInfoVO {

    @ApiModelProperty(value = "任务分配ID")
    private Long id;

    @ApiModelProperty(value = "平台ID")
    private Long platformId;

    @ApiModelProperty(value = "平台名称")
    private String platName;

    @ApiModelProperty("行为ID")
    private Long behaviorId;

    @ApiModelProperty(value = "行为名称")
    private String processorName;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "开始时间")
    private String startTime;
}
