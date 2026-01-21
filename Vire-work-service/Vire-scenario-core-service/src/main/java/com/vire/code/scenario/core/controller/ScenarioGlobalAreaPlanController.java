package com.vire.code.scenario.core.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.area.*;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanAddGridForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanEditForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanSearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;
import com.vire.code.scenario.core.service.IScenarioGlobalAreaBoundaryPointService;
import com.vire.code.scenario.core.service.IScenarioGlobalAreaPlanService;
import io.swagger.annotations.Api;

import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * <p>
 * 全局区域规划表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@RestController
@Api(tags = "全局区域规划表服务", value = "全局区域规划表服务")
@RequestMapping("/scenario-global-area-plan")
public class ScenarioGlobalAreaPlanController {

    @Resource
    private IScenarioGlobalAreaPlanService scenarioGlobalAreaPlanService;

    @GetMapping
    @ApiOperation(value = "获取全局区域规划列表")
    public Result<List<ScenarioAreaPlanVO>> list(ScenarioGlobalAreaPlanSearchForm scenarioGlobalAreaPlanSearchForm) {
        return Result.success(scenarioGlobalAreaPlanService.list(scenarioGlobalAreaPlanSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存全局区域规划")
    public Result<?> create(@Valid @RequestBody ScenarioGlobalAreaPlanAddForm scenarioGlobalAreaPlanAddForm) {
        scenarioGlobalAreaPlanService.create(scenarioGlobalAreaPlanAddForm);
        return Result.success();
    }

    @PostMapping("/save-area-plan-grid")
    @ApiOperation(value = "保存全局区域规划-网格")
    public Result<?> saveAreaPlanGrid(@Valid @RequestBody ScenarioGlobalAreaPlanAddGridForm zoneAddGridForm) {
        scenarioGlobalAreaPlanService.saveAreaPlanGrid(zoneAddGridForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改全局区域规划")
    public Result<?> update(@Valid @RequestBody ScenarioGlobalAreaPlanEditForm areaPlanEditForm) {
        scenarioGlobalAreaPlanService.update(areaPlanEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除全局区域规划")
    public Result<?> delete(@RequestParam(value = "id")Long id) {
        scenarioGlobalAreaPlanService.delete(id);
        return Result.success();
    }

}
