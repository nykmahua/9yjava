package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.environment.EnvironmentEditForm;
import com.vire.code.scenario.core.entity.vo.scenario.environment.EnvironmentParamVO;
import com.vire.code.scenario.core.service.IEnvironmentalService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/environmental")
@Validated
@Api(value = "环境-新", tags = "环境-新")
public class EnvironmentalController {

    @Resource
    private IEnvironmentalService environmentalService;

    @PostMapping
    @ApiOperation(value = "保存环境")
    public Result<Void> save(@Valid EnvironmentEditForm req) {
        environmentalService.saveEnvironment(req);
        return Result.success();
    }

    @GetMapping
    @ApiOperation(value = "获取环境")
    public Result<EnvironmentParamVO> get(Long scenarioId) {
        return Result.success(environmentalService.getEnvironmental(scenarioId));
    }
}
