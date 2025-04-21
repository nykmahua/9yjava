package com.vire.code.user.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.user.entity.response.PermissionNodeResp;
import com.vire.code.user.service.PermissionCacheService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import com.vire.code.base.utils.LoginUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * @author liaojc
 * @date 2024/8/27 9:54
 */
@RestController
@RequestMapping("/permission")
@Api(value = "权限控制器", tags = "权限控制器")
public class PermissionController {

    @Autowired
    private PermissionCacheService permissionCacheService;


    @ApiOperation(value = "获取系统权限树")
    @GetMapping("/permissionTree")
    public Result<List<PermissionNodeResp>> allPermissionTree() {
        return Result.success(permissionCacheService.allPermissionTree());
    }

    /**
     * 不需要权限校验, 正常登陆的用户都能获取到
     *
     * @return 获取当前用户对应角色的权限树
     */
    @ApiOperation(value = "获取用户权限树")
    @GetMapping("/currentUserPermissionTree")
    public Result<List<PermissionNodeResp>> currentUserPermissionTree() {
        Long userId = LoginUtil.currentUserId();
        return Result.success(permissionCacheService.currentUserPermissionTree(userId));
    }

    /**
     * 用于对角色的权限编辑
     * 角色权限查看权限
     *
     * @param roleId 角色ID
     * @return 角色对应的权限列表
     */
    @ApiOperation(value = "获取角色权限列表")
    @GetMapping("/rolePermissionList")
    public Result<Set<Long>> rolePermissionIds(@RequestParam("roleId") Long roleId) {
        return Result.success(permissionCacheService.rolePermissionList(roleId));
    }

    /**
     * 用于对角色权限的展示
     * 有角色权限查看权限即可
     *
     * @param roleId 角色ID
     * @return 角色对应的权限树
     */
    @ApiOperation(value = "获取角色权限树")
    @GetMapping("/rolePermissionTree")
    public Result<List<PermissionNodeResp>> rolePermissionTree(@RequestParam("roleId") Long roleId) {
        return Result.success(permissionCacheService.rolePermissionTree(roleId));
    }
}
