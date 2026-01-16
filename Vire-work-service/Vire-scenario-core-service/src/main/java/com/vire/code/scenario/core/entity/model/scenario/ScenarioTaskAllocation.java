package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 想定任务分配表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-30 11:37:48
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SCENARIO_TASK_ALLOCATION")
@ApiModel(value = "ScenarioTaskAllocation", description = "想定任务分配表实体类")
public class ScenarioTaskAllocation extends ScenarioBaseEntity {
    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    /**
     * 版本ID
     */
    @ApiModelProperty("版本ID")
    @TableField("VERSION_ID")
    private Long versionId;

    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    @TableField("PLATFORM_ID")
    private Long platformId;

    /**
     * 行为ID
     */
    @ApiModelProperty("行为ID")
    @TableField("BEHAVIOR_ID")
    private Long behaviorId;

    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    @TableField("START_TIME")
    private BigDecimal startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    @TableField("END_TIME")
    private BigDecimal endTime;

    /**
     * 额外脚本
     */
    @ApiModelProperty("额外脚本")
    @TableField("EXTRA_SCRIPT")
    private String extraScript;
}
