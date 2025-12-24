package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteEditForm;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanVO;
import com.vire.code.scenario.core.service.IScenarioRoutePlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/scenario-route-plan")
@Validated
@Api(value = "路径规划-新", tags = "路径规划-新")
public class ScenarioRoutePlanController {

    @Resource
    private IScenarioRoutePlanService routePlanService;

    @GetMapping
    @ApiOperation(value = "获取全局路径规划列表")
    public Result<List<ScenarioRoutePlanVO>> selectGlobalList(Long scenarioId) {
        return Result.success(routePlanService.selectGlobalRoutePlanVOList(scenarioId));
    }

    @PostMapping
    @ApiOperation(value = "保存路径规划")
    public Result<Void> save(@Valid @RequestBody ScenarioRouteAddForm routeAddForm) {
        routePlanService.saveRoutePlan(routeAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "编辑路径规划")
    public Result<Void> edit(@Valid @RequestBody ScenarioRouteEditForm routeEditForm) {
        routePlanService.editRoutePlan(routeEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除路径规划")
    public Result<Void> delete(@Valid @RequestBody ScenarioRouteDeleteForm routeDeleteForm) {
        routePlanService.delete(routeDeleteForm);
        return Result.success();
    }
}
