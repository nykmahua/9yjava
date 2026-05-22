package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.BehaviorTreeWithPhaseVo;
import com.vire.code.scenario.scenario.service.TaskAssignService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "任务分配")
@RestController
@RequestMapping("/task-assign")
public class TaskAssignController {

    @Autowired
    private TaskAssignService taskAssignService;

    @ApiOperation(value = "获取所有平台的行为树时段")
    @GetMapping("/allPlatformBehaviorPhases")
    public Result<Map<String, List<BehaviorTreeWithPhaseVo>>> allPlatformBehaviorPhases(@RequestParam String scenarioEditId) {
        return Result.success(taskAssignService.allPlatformBehaviorPhases(scenarioEditId));
    }

    @ApiOperation(value = "获取指定平台的行为树详情")
    @PostMapping("/platformBehaviorTrees")
    public Result<List<BehaviorTreeWithPhaseVo>> platformBehaviorTrees(@RequestParam String scenarioEditId,
                                                                       @RequestBody @Validated TaskGetPlatBehaviorTreeForm req) {
        return Result.success(taskAssignService.platformBehaviorTrees(scenarioEditId, req.getPlatformName(), req.getProcessName()));
    }

    @ApiOperation(value = "任务分配")
    @PostMapping("/assign")
    @Deprecated
    public Result<?> assign(@RequestParam String scenarioEditId, @RequestBody @Validated TaskAssignForm taskAssignForm) {
        taskAssignService.taskAssign(scenarioEditId, taskAssignForm);
        return Result.success();
    }

    @ApiOperation(value = "任务时间调整")
    @PostMapping("/reAssign")
    public Result<?> reAssign(@RequestParam String scenarioEditId, @RequestBody @Validated TaskReAssignForm taskReAssignForm) {
        taskAssignService.reAssign(scenarioEditId, taskReAssignForm);
        return Result.success();
    }

    @ApiOperation(value = "任务修改")
    @PostMapping("/taskUpdate")
    public Result<?> updateTask(@RequestParam String scenarioEditId, @RequestBody @Validated TaskEditBehaviorTreeForm editBehaviorTreeForm) {
        taskAssignService.updateTask(scenarioEditId, editBehaviorTreeForm);
        return Result.success();
    }

    @ApiOperation(value = "删除任务")
    @DeleteMapping
    public Result<?> deleteTask(@RequestParam String scenarioEditId, @RequestBody @Validated TaskDeleteForm taskDeleteForm) {
        taskAssignService.deleteTask(scenarioEditId, taskDeleteForm);
        return Result.success();
    }

    @ApiOperation(value = "批量任务分配")
    @PostMapping("/batchAssign")
    public Result<?> assign(@RequestParam String scenarioEditId, @RequestBody @Validated BatchTaskAssignForm taskAssignForm) {
        taskAssignService.batchTaskAssign(scenarioEditId, taskAssignForm);
        return Result.success();
    }

    @ApiOperation(value = "批量删除任务")
    @PostMapping("/batchDeleteTask")
    public Result<?> batchDeleteTask(@RequestParam String scenarioEditId, @RequestBody @Validated BatchTaskDeleteForm taskDeleteForm) {
        taskAssignService.batchDeleteTask(scenarioEditId, taskDeleteForm);
        return Result.success();
    }
}
