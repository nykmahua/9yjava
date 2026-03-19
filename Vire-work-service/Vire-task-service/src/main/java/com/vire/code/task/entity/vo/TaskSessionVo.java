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

package com.vire.code.task.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 任务会话Vo类
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-03-18 11:32:47
 */
@Data
@ApiModel(value = "TaskSessionVo", description = "任务会话Vo类")
public class TaskSessionVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 用户
     */
    @ApiModelProperty("用户ID")
    private List<User> users;

    /**
     * 会话ID
     */
    @ApiModelProperty("会话ID")
    private String sessionId;


    /**
     * 任务状态
     */
    @ApiModelProperty(value = "任务状态", notes = "0: 等待中\n1: 执行中\n2: 暂停中\n3: 成功\n4: 失败", allowableValues = "0,1,2,3,4")
    private Integer status;

    /**
     * 任务执行进度
     */
    @ApiModelProperty(value = "任务执行进度")
    private Double percentage;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "任务执行进度")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdTime;


    @Data
    public static class User {

        @ApiModelProperty(value = "用户ID")
        private Long id;

        @ApiModelProperty(value = "用户名")
        private String username;

    }

}
