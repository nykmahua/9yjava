package com.vire.code.task.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.vire.code.base.mybatis.typehandlers.LongListTypeHandler;
import lombok.Data;

import java.util.Date;
import java.util.List;


/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:25
 */
@Data
@TableName(value = "TASK", autoResultMap = true)
public class Task {

    /**
     * 任务ID
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 任务管理ID
     */
    private Long taskMId;

    /**
     * 节点ID
     */
    @TableField(value = "NODE_ID")
    private Long nodeId;

    /**
     * 任务名称
     */
    @TableField(value = "NAME")
    private String name;

    @TableField(value = "SHOW_NAME")
    private String showName;

    /**
     * 任务类型
     */
    @TableField(value = "TYPE")
    private Integer type;

    /**
     * 任务执行状态
     */
    @TableField(value = "STATUS")
    private Integer status;

    @TableField(value = "MESSAGE")
    private String message;

    /**
     * 任务进度条
     */
    @TableField(value = "PERCENT_RATE")
    private Double percentRate;

    /**
     * 任务额外信息
     */
    @TableField(value = "EXTRA")
    private String extra;

    @TableField(value = "USER_ID")
    private Long userId;

    /**
     * 想定ID(想定/案例）
     */
    @TableField(value = "SCENARIO_ID")
    private Long scenarioId;

    /**
     * 任务开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "START_TIME")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "END_TIME")
    private Date endTime;

    @TableField(value = "EXPIRE_TIME")
    private Long expireTime;

//    @TableField(value = "CREATED_BY")
//    private Long createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;

    @TableField(value = "UUID")
    private String uuid;

    @TableField(value = "NODE_IDS", typeHandler = LongListTypeHandler.class)
    private List<Long> nodeIds;

}
