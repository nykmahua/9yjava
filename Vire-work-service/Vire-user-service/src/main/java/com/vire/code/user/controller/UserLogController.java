package com.vire.code.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.entity.vo.Result;
import com.vire.code.user.entity.req.UserOperLogAddReq;
import com.vire.code.user.entity.req.UserOperLogQueryReq;
import com.vire.code.user.entity.response.StatisticsScenarioRecordVO;
import com.vire.code.user.entity.response.UserOperLogResp;
import com.vire.code.user.service.UserOperLogService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import com.vire.code.base.utils.LoginUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author liaojc
 * @date 2024/8/27 17:23
 */
@Api(value = "用户操作记录", tags = "用户操作记录")
@RestController
@RequestMapping("/userLog")
public class UserLogController {

    @Autowired
    private UserOperLogService userOperLogService;

    @ApiOperation(value = "记录操作")
    @PostMapping("/log")
    public Result log(@RequestBody @Validated UserOperLogAddReq req) {
        userOperLogService.log(LoginUtil.currentUserId(), req);
        return Result.success("操作成功");
    }

    @ApiOperation(value = "查询操作记录")
    @PostMapping("list")
    public Result<Page<UserOperLogResp>> pageList(@RequestBody UserOperLogQueryReq req) {
        return Result.success(userOperLogService.pageList(req));
    }

    @ApiOperation(value = "统计想定操作记录")
    @GetMapping("/statistics-scenario-operation-record")
    public Result<StatisticsScenarioRecordVO> statisticsScenarioRecord() {
        return Result.success(userOperLogService.statisticsScenarioRecord());
    }
}
