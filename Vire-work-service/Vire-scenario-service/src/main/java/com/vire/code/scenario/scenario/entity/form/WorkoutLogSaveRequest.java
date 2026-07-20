package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 训练记录创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-18 15:57:59
 */
@Data
@ApiModel(value = "WorkoutLogSaveRequest", description = "训练记录创建请求")
public class WorkoutLogSaveRequest {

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

    @ApiModelProperty(value = "描述", required = false)
    private String description;

    @ApiModelProperty(value = "回放标识", required = true)
    private String uniqueId;

}
