package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteEditForm;
import com.vire.code.scenario.core.entity.vo.RouteVO;
import com.vire.code.scenario.core.service.IRoutePlanService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/route-plan")
@Validated
public class RoutePlanController {

    @Resource
    private IRoutePlanService routePlanService;

    @GetMapping
    public Result<List<RouteVO>> list(Long scenarioId) {
        return Result.success(routePlanService.selectRoutePlanVOList(scenarioId));
    }

    @PostMapping
    public void save(RouteAddForm routeAddForm) {
        routePlanService.saveRoutePlan(routeAddForm);
    }

    @PutMapping
    public void edit(RouteEditForm routeEditForm) {
        routePlanService.editRoutePlan(routeEditForm);
    }
}
