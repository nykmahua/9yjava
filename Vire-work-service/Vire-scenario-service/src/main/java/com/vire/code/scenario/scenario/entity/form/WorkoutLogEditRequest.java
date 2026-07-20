package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 训练记录修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-18 15:57:59
 */
@Data
@ApiModel(value = "WorkoutLogEditRequest", description = "训练记录修改请求")
public class WorkoutLogEditRequest {

    @ApiModelProperty(value = "ID", required = false)
    private Long id;

    @ApiModelProperty(value = "飞控操作人员", required = false)
    private String flightControl;

    @ApiModelProperty(value = "载荷操作人员", required = false)
    private String payloadOperator;

    @ApiModelProperty(value = "链路操作人员", required = false)
    private String linkOperator;

    @ApiModelProperty(value = "情报操作人员", required = false)
    private String intelligenceOperatives;

    @ApiModelProperty(value = "观摩人员", required = false)
    private String observers;

    @ApiModelProperty(value = "教员", required = false)
    private String teacher;

    @ApiModelProperty(value = "评估id（预留字段）", required = false)
    private Long assessmentId;

    @ApiModelProperty(value = "描述", required = false)
    private String description;

    @ApiModelProperty(value = "想定运行时间", required = false)
    private LocalDateTime runnerTime;

}
