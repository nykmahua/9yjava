package com.vire.code.scenario.core.controller;

import com.vire.code.scenario.core.entity.form.scenario.area.AreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ZoneAddGridForm;
import com.vire.code.scenario.core.service.IAreaPlanService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/area-plan")
@Validated
public class AreaPlanController {

    @Resource
    private IAreaPlanService areaPlanService;

    @GetMapping
    public void list(Long scenarioId) {
        areaPlanService.getGlobalAreaPlan(scenarioId);
    }

    @PostMapping
    public void save(AreaPlanAddForm areaPlanAddForm) {
        areaPlanService.saveAreaPlan(areaPlanAddForm);
    }

    @PostMapping("/save-area-plan-grid")
    public void saveAreaPlanGrid(ZoneAddGridForm zoneAddGridForm) {
        areaPlanService.saveAreaPlanGrid(zoneAddGridForm);
    }


}
