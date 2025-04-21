package com.vire.code.user.controller;

import com.vire.code.base.entity.vo.UserInfoDto;
import com.vire.code.entity.vo.Result;
import com.vire.code.user.entity.req.ExistPermissionReq;
import com.vire.code.user.entity.response.UserInfoResp;
import com.vire.code.user.service.PermissionCacheService;
import com.vire.code.user.service.UserInfoService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author liaojc
 * @date 2024/8/26 10:27
 */
@RestController
@RequestMapping("/api/userInfo")
@NoLogin
@Api(value = "用户信息API", tags = "用户信息API")
public class UserInfoApiController {

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private PermissionCacheService permissionCacheService;

    /**
     * 判断用户是否有效, 供鉴权逻辑调用, 其他业务谨慎使用
     *
     * @param userId
     * @return
     */
    @GetMapping("/isValidUser")
    @ApiOperation(value = "判断用户是否有效")
    public Result<Boolean> isValidUser(@RequestParam("userId") @ApiParam("用户ID") @NotNull Long userId) {
        return Result.success(userInfoService.isValidUser(userId));
    }

    @GetMapping("/userInfo")
    public Result<UserInfoDto> userInfo(@RequestParam("userId") Long userId) {
        return Result.success(userInfoService.userInfoInner(userId));
    }

    @PostMapping("/existPermissions")
    @ApiOperation(value = "判断用户是否包含所有指定权限")
    public Result<Boolean> existPermissions(@RequestBody ExistPermissionReq req) {
        return Result.success(permissionCacheService.isContainAllPermissions(req.getUserId(), req.getPermissionCodes()));
    }

    @ApiOperation(value = "获取用户名称映射")
    @PostMapping("/userNameMap")
    Result<Map<Long, String>> userNameMap(@RequestBody List<Long> userIds) {
        return Result.success(userInfoService.userNameInfoMap(userIds));
    }

}
