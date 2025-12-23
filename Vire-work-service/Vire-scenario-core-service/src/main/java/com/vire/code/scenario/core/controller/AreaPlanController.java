package com.vire.code.scenario.core.controller;

import com.vire.code.scenario.core.entity.form.scenario.area.AreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ZoneAddGridForm;
import com.vire.code.scenario.core.service.IAreaPlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/area-plan")
@Validated
@Api(value = "区域规划-新", tags = "区域规划-新")
public class AreaPlanController {

    @Resource
    private IAreaPlanService areaPlanService;

    @GetMapping
    @ApiOperation(value = "获取全局区域规划列表")
    public void list(Long scenarioId) {
        areaPlanService.getGlobalAreaPlan(scenarioId);
    }

    @PostMapping
    @ApiOperation(value = "保存区域规划")
    public void save(@Valid @RequestBody AreaPlanAddForm areaPlanAddForm) {
        areaPlanService.saveAreaPlan(areaPlanAddForm);
    }

    @PostMapping("/save-area-plan-grid")
    @ApiOperation(value = "保存区域规划-网格")
    public void saveAreaPlanGrid(@Valid @RequestBody ZoneAddGridForm zoneAddGridForm) {
        areaPlanService.saveAreaPlanGrid(zoneAddGridForm);
    }


}
