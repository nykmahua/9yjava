package com.vire.code.scenario.core.entity.vo.scenario.task;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioTaskAllocationVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    private String actionJson;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    private String label;

    @ApiModelProperty(value = "平台名称")
    private String platformName;

    @ApiModelProperty(value = "行为名称")
    private String processorName;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty("平台ID")
    private Long platformId;

    @ApiModelProperty("行为ID")
    private Long behaviorId;
}
