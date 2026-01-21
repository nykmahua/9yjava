package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.global.route.ScenarioGlobalRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.global.route.ScenarioGlobalRouteEditForm;
import com.vire.code.scenario.core.entity.form.scenario.global.route.ScenarioGlobalRouteSearchForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteEditForm;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanVO;
import com.vire.code.scenario.core.service.IScenarioGlobalAreaBoundaryPointService;
import com.vire.code.scenario.core.service.IScenarioGlobalRoutePlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 路径规划表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@RestController
@Api(tags = "全局路径规划表服务", value = "全局路径规划表服务")
@RequestMapping("/scenario-global-route-plan")
public class ScenarioGlobalRoutePlanController {

    @Resource
    private IScenarioGlobalRoutePlanService scenarioGlobalRoutePlanService;

    @GetMapping
    @ApiOperation(value = "获取全局路径规划列表")
    public Result<List<ScenarioRoutePlanVO>> list(ScenarioGlobalRouteSearchForm scenarioGlobalRouteSearchForm){
        return Result.success(scenarioGlobalRoutePlanService.list(scenarioGlobalRouteSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存路径规划")
    public Result<?> create(@Valid @RequestBody ScenarioGlobalRouteAddForm routeAddForm) {
        scenarioGlobalRoutePlanService.create(routeAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "编辑路径规划")
    public Result<?> edit(@Valid @RequestBody ScenarioGlobalRouteEditForm routeEditForm) {
        scenarioGlobalRoutePlanService.editRoutePlan(routeEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除路径规划")
    public Result<?> delete(@RequestParam(value = "id")Long id) {
        scenarioGlobalRoutePlanService.delete(id);
        return Result.success();
    }
}
