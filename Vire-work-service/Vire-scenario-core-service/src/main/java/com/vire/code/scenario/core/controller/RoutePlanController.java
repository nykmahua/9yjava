package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteEditForm;
import com.vire.code.scenario.core.entity.vo.RouteVO;
import com.vire.code.scenario.core.service.IRoutePlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/route-plan")
@Validated
@Api(value = "路径规划-新", tags = "路径规划-新")
public class RoutePlanController {

    @Resource
    private IRoutePlanService routePlanService;

    @GetMapping
    @ApiOperation(value = "获取路径规划列表")
    public Result<List<RouteVO>> list(Long scenarioId) {
        return Result.success(routePlanService.selectRoutePlanVOList(scenarioId));
    }

    @PostMapping
    @ApiOperation(value = "保存路径规划")
    public Result<Void> save(@Valid @RequestBody RouteAddForm routeAddForm) {
        routePlanService.saveRoutePlan(routeAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "编辑路径规划")
    public Result<Void> edit(@Valid @RequestBody RouteEditForm routeEditForm) {
        routePlanService.editRoutePlan(routeEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除路径规划")
    public Result<Void> delete(@Valid @RequestBody RouteDeleteForm routeDeleteForm) {
        routePlanService.delete(routeDeleteForm);
        return Result.success();
    }
}
