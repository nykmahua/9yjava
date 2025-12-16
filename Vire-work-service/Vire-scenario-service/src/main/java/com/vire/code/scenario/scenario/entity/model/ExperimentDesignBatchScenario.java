package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.scenario.enums.experiment.ExperimentDesignMethod;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 15:51
 */
@TableName("SXD_EXPERIMENT_DESIGN_BATCH_SCENARIO")
@Data
public class ExperimentDesignBatchScenario {
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 方案ID
     */
    private Long designId;
    /**
     * 方案名称
     */
    private String name;
    /**
     * 设计方法
     */
    private ExperimentDesignMethod designMethod;
    /**
     * 描述
     */
    private String description;
    /**
     * 想定id
     */
    private Long scenarioId;
    /**
     * 启动文件
     */
    private String startupFile;

    /**
     * 试验场景
     */
    private String designScenario;

    /**
     * 用户Id
     */
    private Long userId;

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
