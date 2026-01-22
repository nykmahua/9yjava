package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignModifyRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskModifyRequest;
import com.vire.code.scenario.scenario.entity.vo.ExperimentTaskVo;
import com.vire.code.scenario.scenario.service.IExperimentTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 想定实验任务服务
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-01-20 10:59:18
 */
@RestController
@Api(tags = "想定实验任务服务", value = "想定实验任务服务")
@RequestMapping("/experiment-task")
public class ExperimentTaskController {

    @Autowired
    private IExperimentTaskService experimentTaskService;

    @GetMapping("")
    @ApiOperation(value = "获取想定实验任务列表", notes = "获取想定实验任务列表")
    public Result<List<ExperimentTaskVo>> getList() {
        List<ExperimentTaskVo> experimentTaskList = experimentTaskService.getList();
        return Result.success(experimentTaskList);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取想定实验任务", notes = "根据想定ID获取想定实验任务")
    public Result<ExperimentTaskVo> getById(@ApiParam(value = "想定实验任务ID") @PathVariable long id) {
        ExperimentTaskVo experimentTask = experimentTaskService.getById(id);
        return Result.success(experimentTask);
    }

    @PostMapping("")
    @ApiOperation(value = "创建想定实验任务")
    public Result<Long> create(@Validated @RequestBody ExperimentTaskCreateRequest request) {
        Long id = experimentTaskService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改想定实验任务")
    public Result<?> modify(@ApiParam(value = "想定实验任务ID") @PathVariable long id,
                            @Validated @RequestBody ExperimentTaskModifyRequest request) {
        experimentTaskService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除想定实验任务")
    public Result<?> remove(@ApiParam(value = "想定实验任务ID") @PathVariable long id) {
        experimentTaskService.remove(id);
        return Result.success();
    }

    @DeleteMapping("/{id}/design/{taskDesignId}")
    @ApiOperation(value = "删除任务设计", notes = "删除任务设计")
    public Result<?> removeTaskDesign(
            @ApiParam(value = "想定实验任务ID") @PathVariable long id,
            @ApiParam(value = "任务设计ID") @PathVariable long taskDesignId) {
        experimentTaskService.removeDesign(taskDesignId);
        return Result.success();
    }

    @PostMapping("/{id}/run")
    @ApiOperation(value = "运行任务", notes = "运行任务")
    public Result<?> run(
            @ApiParam(value = "想定实验任务ID") @PathVariable long id
    ) {
        experimentTaskService.run(id);
        return Result.success();
    }

}
