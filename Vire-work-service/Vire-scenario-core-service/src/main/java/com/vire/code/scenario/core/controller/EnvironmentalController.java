package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.environment.EnvironmentEditForm;
import com.vire.code.scenario.core.entity.vo.scenario.environment.EnvironmentParamVO;
import com.vire.code.scenario.core.service.IEnvironmentalService;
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
public class EnvironmentalController {

    @Resource
    private IEnvironmentalService environmentalService;

    @PostMapping
    public void save(@Valid EnvironmentEditForm req) {
        environmentalService.saveEnvironment(req);
    }

    @GetMapping
    public Result<EnvironmentParamVO> get(Long scenarioId) {
        return Result.success(environmentalService.getEnvironmental(scenarioId));
    }
}
