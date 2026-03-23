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

package com.vire.code.task.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 任务会话加入请求
 * </p>
 *
 * @author hfs@vire.cn
 * @since 2026-03-18 11:32:47
 */
@Data
@ApiModel(value = "TaskSessionJoinRequest", description = "任务会话加入请求")
public class TaskSessionJoinRequest {

    /**
     * 会话ID
     */
    @ApiModelProperty(value = "会话ID", required = false)
    private String sessionId;


}
