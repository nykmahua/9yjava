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

package com.vire.code.task.controller;

import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.task.entity.form.TaskSessionJoinRequest;
import com.vire.code.task.entity.vo.TaskSessionVo;
import com.vire.code.task.service.ITaskSessionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 任务会话服务
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-18 11:32:47
 */
@RestController
@Api(tags = "任务会话服务", value = "任务会话服务")
@RequestMapping("/task-session")
public class TaskSessionController {

    @Autowired
    private ITaskSessionService taskSessionService;

    @GetMapping
    @ApiOperation(value = "获取任务会话列表", notes = "获取任务会话列表")
    public Result<List<TaskSessionVo>> getList(
            @ApiParam @RequestParam Long scenarioId
    ) {
        List<TaskSessionVo> taskSessionList = taskSessionService.getList(scenarioId);
        return Result.success(taskSessionList);
    }

    @PostMapping("/join")
    @ApiOperation(value = "加入任务会话")
    public Result<?> join(@Validated @RequestBody TaskSessionJoinRequest request) {
        taskSessionService.join(request.getSessionId(), LoginUtil.currentUserId());
        return Result.success();
    }

}
