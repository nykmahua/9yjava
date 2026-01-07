package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.task.*;
import com.vire.code.scenario.core.entity.vo.scenario.task.ScenarioTaskAllocationInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.task.ScenarioTaskAllocationVO;
import com.vire.code.scenario.core.service.IScenarioTaskAllocationService;
import io.swagger.annotations.Api;

import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 想定任务分配表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-30 11:37:48
 */
@RestController
@Api(tags = "想定任务分配表服务", value = "想定任务分配表服务")
@RequestMapping("/scenario-task-allocation")
@Validated
public class ScenarioTaskAllocationController {

    @Resource
    private IScenarioTaskAllocationService scenarioTaskAllocationService;

    @GetMapping
    @ApiOperation(value = "任务分配列表")
    public Result<Map<String, List<ScenarioTaskAllocationVO>>> list(ScenarioTaskAllocationSearchForm scenarioTaskAllocationSearchForm) {
        return Result.success(scenarioTaskAllocationService.selectList(scenarioTaskAllocationSearchForm));
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取任务详情")
    public Result<ScenarioTaskAllocationInfoVO> getInfo(ScenarioTaskAllocationInfoForm scenarioTaskAllocationInfoForm) {
        return Result.success(scenarioTaskAllocationService.getInfo(scenarioTaskAllocationInfoForm));
    }

    @PostMapping
    @ApiOperation(value = "新增任务分配")
    public Result<Void> create(@Valid @RequestBody ScenarioTaskAllocationAddForm scenarioTaskAllocationAddForm) {
        scenarioTaskAllocationService.create(scenarioTaskAllocationAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改任务分配")
    public Result<Void> update(@Valid @RequestBody ScenarioTaskAllocationEditForm scenarioTaskAllocationEditForm) {
        scenarioTaskAllocationService.update(scenarioTaskAllocationEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除任务分配")
    public Result<Void> delete(@Valid @RequestBody ScenarioTaskAllocationDeleteForm scenarioTaskAllocationDeleteForm) {
        scenarioTaskAllocationService.delete(scenarioTaskAllocationDeleteForm);
        return Result.success();
    }
}
