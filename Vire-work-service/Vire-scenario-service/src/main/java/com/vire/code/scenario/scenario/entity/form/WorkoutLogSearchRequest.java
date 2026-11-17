package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 训练记录查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-18 15:57:59
 */
@Data
@ApiModel(value = "WorkoutLogSearchRequest", description = "训练记录查询请求")
public class WorkoutLogSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;

    @ApiModelProperty(value = "想定id",required = true)
    private Long scenarioId;

    @ApiModelProperty(value = "回放记录ID")
    private Long recordId;
}
