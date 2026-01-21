package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.vo.CombatStatusTransitionDiagramInfoVO;
import com.vire.code.scenario.module.entity.vo.CombatStatusTransitionDiagramVO;
import com.vire.code.scenario.module.entity.vo.TopOperationConceptVO;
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


    @GetMapping("/top-operation-concept-map")
    @ApiOperation(value = "顶层作战概念图")
    public Result<List<TopOperationConceptVO>> topOperationConceptMap(@RequestParam(value = "scenarioEditId",required = false) String scenarioEditId,@RequestParam(value = "scenarioId",required = false) Long scenarioId) {
        return Result.success(systemDesignService.topOperationConceptMap(scenarioEditId,scenarioId));
    }

    @GetMapping("/combat-status-transition-diagram")
    @ApiOperation(value = "作战状态转换图")
    public Result<CombatStatusTransitionDiagramInfoVO> combatStatusTransitionDiagram(@RequestParam(value = "scenarioEditId",required = false) String scenarioEditId, @RequestParam(value = "scenarioId",required = false)Long scenarioId) {
        return Result.success(systemDesignService.combatStatusTransitionDiagram(scenarioEditId,scenarioId));
    }

    @GetMapping("/combat-resource-flow-diagram")
    @ApiOperation(value = "作战资源流表述图")
    public Result<List<CombatResourceFlowVO>> combatResourceFlowDiagram(@RequestParam(value = "scenarioEditId",required = false) String scenarioEditId,@RequestParam(value = "scenarioId",required = false)Long scenarioId) {
        return Result.success(systemDesignService.combatResourceFlowDiagram(scenarioEditId,scenarioId));
    }
}
