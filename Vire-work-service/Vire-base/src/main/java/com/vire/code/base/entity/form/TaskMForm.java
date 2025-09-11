package com.vire.code.base.entity.form;

import lombok.Data;

import java.util.Date;

/**
 * 进行任务管理
 *
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:43
 */
@Data
public class TaskMForm {

    /**
     * 任务管理ID
     */
    private Long id;

    /**
     * 任务名称
     */
    private String name;

    /**
     * 任务类型
     *
     * @see com.vire.code.base.enums.TaskTypeEnum
     */
    private Integer type;

    /**
     * 额外信息
     */
    private String extra;

    /**
     * 试验设计ID
     */
    private Long designId;
    /**
     * 试验设计ID+时间戳
     * 批次ID, example: 1#20250030134711
     */
    private String batchId;

    private Long scenarioId;

    private Long createdBy;

    private Date createdTime;

    private Date updatedTime;
}
