package com.vire.code.task.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@Data
@AllArgsConstructor
@ApiModel(value = "报错日志统计")
public class ErrorLogStatisticsVo {

    @ApiModelProperty(value = "聚合后的报错总数")
    private Long totalCount;

    @ApiModelProperty(value = "最近发生时间在今日的聚合报错数")
    private Long todayCount;

    @ApiModelProperty(value = "最近发生时间在近7天的聚合报错数")
    private Long recentSevenDaysCount;
}
