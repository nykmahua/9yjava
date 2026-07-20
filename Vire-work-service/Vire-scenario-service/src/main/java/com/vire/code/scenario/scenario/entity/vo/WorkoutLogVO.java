package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * 训练记录VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-18 15:57:59
 */
@Data
@ApiModel(value = "WorkoutLogVO", description = "训练记录VO类")
public class WorkoutLogVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 飞控操作人员
     */
    @ApiModelProperty("飞控操作人员")
    private String flightControl;

    /**
     * 载荷操作人员
     */
    @ApiModelProperty("载荷操作人员")
    private String payloadOperator;

    /**
     * 链路操作人员
     */
    @ApiModelProperty("链路操作人员")
    private String linkOperator;

    /**
     * 情报操作人员
     */
    @ApiModelProperty("情报操作人员")
    private String intelligenceOperatives;

    /**
     * 观摩人员
     */
    @ApiModelProperty("观摩人员")
    private String observers;

    /**
     * 教员
     */
    @ApiModelProperty("教员")
    private String teacher;

    /**
     * 评估id（预留字段）
     */
    @ApiModelProperty("评估id（预留字段）")
    private Long assessmentId;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    private String description;

    /**
     * 想定运行时间
     */
    @ApiModelProperty("想定运行时间")
    private LocalDateTime runnerTime;

    /**
     * 回放标识
     */
    @ApiModelProperty("回放标识")
    private String uniqueId;

    private Long runnerNumber;
    private String name;
    private String actionTime;
    private String groupName;
    private Long recordId;


}
