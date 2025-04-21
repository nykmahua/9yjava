package com.vire.code.task.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * 进行任务管理
 *
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:43
 */
@Data
@TableName(value = "TASK_M")
public class TaskM {

    /**
     * 任务管理ID
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 任务名称
     */
    @TableField(value = "NAME")
    private String name;

    /**
     * 任务类型
     *
     * @see com.vire.code.base.enums.TaskTypeEnum
     */
    @TableField(value = "TYPE")
    private Integer type;

    /**
     * 额外信息
     */
    @TableField(value = "EXTRA")
    private String extra;

    /**
     * 试验设计ID
     */
    @TableField(value = "DESIGN_ID")
    private Long designId;
    /**
     * 试验设计ID+时间戳
     * 批次ID, example: 1#20250030134711
     */
    @TableField(value = "BATCH_ID")
    private String batchId;

    @TableField(value = "SCENARIO_ID")
    private Long scenarioId;

    @TableField(value = "CREATED_BY")
    private Long createdBy;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;
}
