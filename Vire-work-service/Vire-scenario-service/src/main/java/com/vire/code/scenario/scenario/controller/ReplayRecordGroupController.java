package com.vire.code.scenario.scenario.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.GroupListInfoVo;
import com.vire.code.scenario.scenario.entity.vo.ReplayRecordGroupListInfoVo;
import com.vire.code.scenario.scenario.service.IGroupService;
import com.vire.code.scenario.scenario.service.IReplayRecordGroupService;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 17:22
 */
@RestController
@Api(tags = "回放记录分组", value = "回放记录分组")
@RequestMapping("/replayRecord/group")
public class ReplayRecordGroupController {

    @Autowired
    private IReplayRecordGroupService replayRecordGroupService;

    @Autowired
    private IReplayRecordService replayRecordService;

    @ApiOperation(value = "添加回放记录分组")
    @PostMapping("/save")
    public Result<String> saveGroup(@RequestBody @Validated ReplayRecordGroupAddForm form) {
        replayRecordGroupService.saveGroup(form);
        return Result.success("添加成功");
    }

    @ApiOperation(value = "编辑回放记录分组")
    @PostMapping("/edit")
    public Result<String> editGroup(@RequestBody @Validated ReplayRecordGroupEditForm form) {
        replayRecordGroupService.editGroup(form);
        return Result.success("修改成功");
    }

    @ApiOperation(value = "回放记录分组列表")
    @PostMapping("/list")
    public Result<List<ReplayRecordGroupListInfoVo>> list(@RequestBody @Validated ReplayRecordGroupSearchForm form) {
        return Result.success(replayRecordGroupService.selectList(form));
    }

    @ApiOperation(value = "删除回放记录分组")
    @DeleteMapping("/delete")
    public Result<String> deleteById(@RequestParam("id") Long id) {
        replayRecordGroupService.deleteById(id);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "删除回放记录分组下所有回放记录")
    @DeleteMapping("/deleteAll")
    public Result<String> deleteAllInGroup(@RequestParam("id") Long id) {
        ReplayRecordDeleteForm form = new ReplayRecordDeleteForm();
        form.setSourceId(null);
        form.setGroupId(id);
        replayRecordService.deleteAll(form, LoginUtil.currentUserId());
        return Result.success("删除成功");
    }

}
