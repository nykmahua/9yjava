package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.vo.CombatResourceFlowVO;
import com.vire.code.scenario.scenario.entity.vo.CombatStatusVO;
import com.vire.code.scenario.scenario.service.ISystemDesignService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "体系设计", value = "体系设计")
@RequestMapping("/system-design")
public class SystemDesignController {

    @Resource
    private ISystemDesignService systemDesignService;


    @GetMapping("/combat-resource-flow")
    @ApiOperation(value = "作战资源流")
    public Result<List<CombatStatusVO>> combatResourceFlow(@RequestParam(value = "scenarioEditId") String scenarioEditId) {
        return Result.success(systemDesignService.combatResourceFlow(scenarioEditId));
    }

    @GetMapping("/combat-status-map")
    @ApiOperation(value = "作战状态图")
    public Result<List<CombatResourceFlowVO>> combatStatusMap(@RequestParam(value = "scenarioEditId") String scenarioEditId) {
        return Result.success(systemDesignService.combatStatusMap(scenarioEditId));
    }
}
