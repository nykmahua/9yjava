/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.task.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.mybatis.typehandlers.LongListTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 任务会话实体类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-18 11:32:47
 */
@Data
@TableName(value = "TASK_SESSION", autoResultMap = true)
@ApiModel(value = "TaskSession", description = "任务会话实体类")
public class TaskSession {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    @TableField(value = "USER_IDS", typeHandler = LongListTypeHandler.class)
    private List<Long> userIds;

    /**
     * 会话ID
     */
    @ApiModelProperty("会话ID")
    @TableField("SESSION_ID")
    private String sessionId;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;

}
