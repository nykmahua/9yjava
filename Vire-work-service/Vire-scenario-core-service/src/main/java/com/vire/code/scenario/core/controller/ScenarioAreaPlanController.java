package com.vire.code.scenario.core.controller;

import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioZoneAddGridForm;
import com.vire.code.scenario.core.service.IScenarioAreaPlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/scenario-area-plan")
@Validated
@Api(value = "区域规划-新", tags = "区域规划-新")
public class ScenarioAreaPlanController {

    @Resource
    private IScenarioAreaPlanService areaPlanService;

    @GetMapping
    @ApiOperation(value = "获取全局区域规划列表")
    public void list(Long scenarioId) {
        areaPlanService.getGlobalAreaPlan(scenarioId);
    }

    @PostMapping
    @ApiOperation(value = "保存区域规划")
    public void save(@Valid @RequestBody ScenarioAreaPlanAddForm areaPlanAddForm) {
        areaPlanService.saveAreaPlan(areaPlanAddForm);
    }

    @PostMapping("/save-area-plan-grid")
    @ApiOperation(value = "保存区域规划-网格")
    public void saveAreaPlanGrid(@Valid @RequestBody ScenarioZoneAddGridForm zoneAddGridForm) {
        areaPlanService.saveAreaPlanGrid(zoneAddGridForm);
    }


}
