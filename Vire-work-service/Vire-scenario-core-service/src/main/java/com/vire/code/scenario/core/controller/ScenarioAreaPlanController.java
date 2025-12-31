package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddGridForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanSearchForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteDeleteForm;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;
import com.vire.code.scenario.core.service.IScenarioAreaPlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/scenario-area-plan")
@Validated
@Api(value = "区域规划-新", tags = "区域规划-新")
public class ScenarioAreaPlanController {

    @Resource
    private IScenarioAreaPlanService areaPlanService;

    @GetMapping
    @ApiOperation(value = "获取全局区域规划列表")
    public Result<List<ScenarioAreaPlanVO>> list(ScenarioAreaPlanSearchForm scenarioAreaPlanSearchForm) {
        return Result.success(areaPlanService.getGlobalAreaPlan(scenarioAreaPlanSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存区域规划")
    public Result<Void> save(@Valid @RequestBody ScenarioAreaPlanAddForm areaPlanAddForm) {
        areaPlanService.saveAreaPlan(areaPlanAddForm);
        return Result.success();
    }

    @PostMapping("/save-area-plan-grid")
    @ApiOperation(value = "保存区域规划-网格")
    public Result<Void> saveAreaPlanGrid(@Valid @RequestBody ScenarioAreaPlanAddGridForm zoneAddGridForm) {
        areaPlanService.saveAreaPlanGrid(zoneAddGridForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除区域规划")
    public Result<Void> delete(@Valid @RequestBody ScenarioAreaPlanDeleteForm areaPlanDeleteForm) {
        areaPlanService.delete(areaPlanDeleteForm);
        return Result.success();
    }


}
