package com.vire.code.user.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.user.entity.req.RoleAddReq;
import com.vire.code.user.entity.req.RoleListSearchReq;
import com.vire.code.user.entity.req.RoleUpdateReq;
import com.vire.code.user.entity.response.RoleInfoResp;
import com.vire.code.user.service.RoleService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/26 17:14
 */
@Api(value = "角色控制器", tags = "角色管理")
@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @ApiOperation(value = "角色列表")
    @PostMapping("/roleList")
    @HasPermission(permission = PermissionConstants.ROLE_VIEW)
    public Result<List<RoleInfoResp>> roleList(@RequestBody RoleListSearchReq req) {
        return Result.success(roleService.roleList(req));
    }

    @ApiOperation(value = "添加角色")
    @PostMapping(value = "/add")
    @HasPermission(permission = PermissionConstants.ROLE_ADD)
    public Result addRole(@RequestBody @Validated RoleAddReq roleAddReq) {
        roleService.addRole(roleAddReq);
        return Result.success("成功");
    }

    @ApiOperation(value = "修改角色")
    @PostMapping(value = "update")
    @HasPermission(permission = PermissionConstants.ROLE_EDIT)
    public Result updateRole(@RequestBody @Validated RoleUpdateReq roleUpdateReq) {
        roleService.updateRole(roleUpdateReq);
        return Result.success("成功");
    }

    @ApiOperation(value = "删除角色")
    @DeleteMapping("/delete")
    @HasPermission(permission = PermissionConstants.ROLE_DEL)
    public Result deleteRole(@RequestParam("roleId") Long roleId) {
        roleService.deleteRole(roleId);
        return Result.success("成功");
    }

}
