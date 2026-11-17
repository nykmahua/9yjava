package com.vire.code.user.controller;

import com.vire.code.base.entity.form.CurrentPasswordVerifyForm;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.user.constants.CommonConstants;
import com.vire.code.user.entity.req.*;
import com.vire.code.user.entity.response.UserInfoResp;
import com.vire.code.user.service.UserInfoService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * @author liaojc
 * @date 2024/8/26 11:01
 */
@RestController
@RequestMapping("/userInfo")
@Api(value = "用户信息接口", tags = "用户信息接口")
public class UserController {

    @Autowired
    private UserInfoService userInfoService;


    @ApiOperation(value = "空接口, 用于刷新过期时间")
    @GetMapping("/heartbeat")
    public Result<?> heartbeat() {
        return Result.success("成功");
    }

    /**
     * 用户个人进行注册
     *
     * @param req
     * @return
     */
    @ApiOperation(value = "注册")
    @PostMapping("/register")
    @NoLogin
    public Result register(@RequestBody @Validated UserRegisterReq req) {
        userInfoService.register(req);
        return Result.success("注册成功");
    }

    @ApiOperation(value = "获取当前用户信息")
    @GetMapping("/currentUserInfo")
    public Result<UserInfoResp> currentUserInfo() {
        Long userId = LoginUtil.currentUserId();
        return Result.success(userInfoService.userInfo(userId));
    }

    @ApiOperation(value = "核对当前登录用户密码，不修改登录状态")
    @PostMapping("/verifyCurrentPassword")
    public Result<Boolean> verifyCurrentPassword(@RequestBody CurrentPasswordVerifyForm form) {
        return Result.success(userInfoService.verifyCurrentPassword(form.getPassword()));
    }

    /**
     * 完成后跳转登录写
     *
     * @param req
     * @return com.vire.code.entity.vo.Result
     * @author tangfh
     * @date 2024/8/26 14:45
     */
    @ApiOperation(value = "修改密码, 完成后前端跳转登录")
    @PostMapping("/updateCurrentPassword")
    public Result updateCurrentPassword(@RequestBody @Validated UserPasswordUpdateReq req) {
        userInfoService.updateUserPassword(LoginUtil.currentUserId(), req);
        return Result.success("成功");
    }

    @ApiOperation(value = "账户列表")
    @PostMapping("/userList")
    @HasPermission(permission = PermissionConstants.USER_VIEW_PERMISSION)
    public Result<List<UserInfoResp>> userList(@RequestBody UserListSearchReq req) {
        return Result.success(userInfoService.userList(req));
    }

    @ApiOperation(value = "添加用户")
    @PostMapping(value = "/add")
    @HasPermission(permission = PermissionConstants.USER_ADD)
    public Result addUser(@RequestBody @Validated UserAddReq userAddReq) {
        userAddReq.setShowName(userAddReq.getUserName());
        userInfoService.addUser(userAddReq);
        return Result.success("成功");
    }

    @ApiOperation(value = "修改用户")
    @PostMapping(value = "update")
    @HasPermission(permission = PermissionConstants.USER_EDIT_BASE_INFO)
    public Result updateUser(@RequestBody @Validated UserUpdateReq userUpdateReq) {
        userInfoService.updateUser(userUpdateReq);
        return Result.success("成功");
    }

    @ApiOperation(value = "冻结账户")
    @PostMapping("/frozenUser")
    @HasPermission(permission = PermissionConstants.USER_EDIT_BASE_INFO)
    public Result frozenUser(@RequestParam("userId") Long userId) {
        userInfoService.frozenUser(userId);
        return Result.success("成功");
    }

    @ApiOperation(value = "冻结账户")
    @PostMapping("/unFrozenUser")
    @HasPermission(permission = PermissionConstants.USER_EDIT_BASE_INFO)
    public Result unFrozenUser(@RequestParam("userId") Long userId) {
        userInfoService.unFrozenUser(userId);
        return Result.success("成功");
    }

    @ApiOperation(value = "重置密码")
    @PostMapping("/resetPassword")
    @HasPermission(permission = PermissionConstants.USER_EDIT_BASE_INFO)
    public Result resetPassword(@RequestParam("userId") Long userId) {
        userInfoService.resetPassword(userId);
        return Result.success(String.format("重置密码成功, 初始密码为%s", CommonConstants.DEFAULT_PASSWORD_NOT_ENCODE));
    }

    @ApiOperation(value = "删除用户")
    @DeleteMapping("/delete")
    @HasPermission(permission = PermissionConstants.USER_DEL)
    public Result deleteUser(@RequestParam("userId") Long userId) {
        userInfoService.deleteUser(userId);
        return Result.success("成功");
    }

    @ApiOperation(value = "获取当前用户的权限")
    @GetMapping("/getResources")
    public Result<?> getResources() {
        return Result.success(userInfoService.getResource());
    }

    /**
     * 给gateway进行调用
     *
     * @param userId
     * @return
     */
    @ApiOperation(value = "校验license")
    @GetMapping("/verifyLicense")
    @NoLogin
    public Result<?> verifyLicense(@RequestParam Long userId) {
        userInfoService.verifyLicense(userId);
        return Result.success();
    }

    @ApiOperation(value = "设置用户使用仿真运行工具状态")
    @PostMapping("/setSimState")
    public Result setSimState(@RequestParam("userId") Long userId, @RequestParam Integer simState) {
        userInfoService.setSimState(userId, simState);
        return Result.success();
    }

    @ApiOperation(value = "查看使用仿真运行工具的用户")
    @GetMapping("/getSimState")
    public Result<Long> getSimState() {
        return Result.success(userInfoService.getSimState());
    }
}
