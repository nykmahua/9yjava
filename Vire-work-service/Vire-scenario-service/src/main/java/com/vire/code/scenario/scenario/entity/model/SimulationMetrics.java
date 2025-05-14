package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.scenario.enums.SimulationMetricsType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 15:15
 */
@Data
@TableName("SXD_SIMULATION_METRICS")
public class SimulationMetrics {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long scenarioId;
    private String startupTxt;
    private Long designId;
    private SimulationMetricsType type;
    private Long metricsId;

    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;
    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

    private Integer isDelete;
}
