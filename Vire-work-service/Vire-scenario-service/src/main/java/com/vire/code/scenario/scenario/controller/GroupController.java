package com.vire.code.scenario.scenario.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.entity.form.CurrentPasswordVerifyForm;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.form.GroupAddForm;
import com.vire.code.scenario.scenario.entity.form.GroupEditForm;
import com.vire.code.scenario.scenario.entity.form.GroupSearchForm;
import com.vire.code.scenario.scenario.entity.form.GroupUpdateMemberForm;
import com.vire.code.scenario.scenario.entity.vo.GroupListInfoVo;
import com.vire.code.scenario.scenario.service.IGroupService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 17:22
 */
@RestController
@Api(tags = "想定库", value = "想定库")
@RequestMapping("/scenario/group")
public class GroupController {

    @Autowired
    private IGroupService groupService;

    @ApiOperation(value = "添加想定库")
    @PostMapping("/save")
    public Result<Long> saveGroup(@RequestBody @Validated GroupAddForm form) {
        Long userId = LoginUtil.currentUserId();
        Long groupId = groupService.saveGroup(userId, form);
        return Result.success(groupId);
    }

    /**
     * 添加默认想定库
     */
    @ApiOperation(value = "添加默认想定库", notes = "添加默认想定库（我的项目）")
    @PostMapping("/addDefault")
    @NoLogin
    public Result<Long> addDefaultGroup(@RequestParam Long userId) {
        LoginUtil.cacheUser(userId);
        GroupAddForm form = new GroupAddForm();
        form.setIsCase(Constants.IS_CASE_NO);
        form.setName("我的项目");
        form.setName("我的项目");
        return saveGroup(form);
    }

    @ApiOperation(value = "编辑想定库分组", notes = "个人项目仅拥有者可编辑，需在JSON请求体中提供当前登录用户密码；name、remark至少修改一项")
    @PostMapping("/edit")
    public Result<String> editGroup(@RequestBody @Validated GroupEditForm form) {
        groupService.editGroup(form);
        return Result.success("修改成功");
    }

    @ApiOperation(value = "想定库列表")
    @PostMapping("/list")
    public Result<Page<GroupListInfoVo>> list(@RequestBody @Validated GroupSearchForm form) {
        Page<GroupListInfoVo> data = groupService.selectList(LoginUtil.currentUserId(), form);
        return Result.success(data);
    }

    @ApiOperation(value = "删除想定库")
    @DeleteMapping("/delete")
    public Result<String> deleteById(@RequestParam("id") Long id,
                                   @RequestBody(required = false) CurrentPasswordVerifyForm form) {
        groupService.deleteById(LoginUtil.currentUserId(), id, form == null ? null : form.getPassword());
        return Result.success("删除成功");
    }

    @ApiOperation(value = "删除项目下所有想定")
    @DeleteMapping("/deleteAll")
    public Result<String> deleteAllInGroup(@RequestParam("id") Long id) {
        groupService.deleteAllInGroup(LoginUtil.currentUserId(), id);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "更新项目成员")
    @PostMapping("/updateMembers")
    public Result<String> updateMembers(@RequestBody @Validated GroupUpdateMemberForm form) {
        groupService.updateMembers(form);
        return Result.success("更新成功");
    }

    @ApiOperation(value = "获取项目成员列表")
    @GetMapping("/getMembers")
    public Result<List<Long>> getMembers(@RequestParam("id") Long id) {
        List<Long> members = groupService.getMembers(id);
        return Result.success(members);
    }

}
