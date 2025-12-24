package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.environment.ScenarioEnvironmentEditForm;
import com.vire.code.scenario.core.entity.vo.scenario.environment.ScenarioEnvironmentInfoVO;
import com.vire.code.scenario.core.service.IScenarioEnvironmentalService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/scenario-environmental")
@Validated
@Api(value = "环境-新", tags = "环境-新")
public class ScenarioEnvironmentalController {

    @Resource
    private IScenarioEnvironmentalService environmentalService;

    @PostMapping
    @ApiOperation(value = "保存环境")
    public Result<Void> save(@Valid @RequestBody ScenarioEnvironmentEditForm req) {
        environmentalService.saveEnvironment(req);
        return Result.success();
    }

    @GetMapping
    @ApiOperation(value = "获取环境")
    public Result<ScenarioEnvironmentInfoVO> get(Long scenarioId) {
        return Result.success(environmentalService.getEnvironmental(scenarioId));
    }
}
