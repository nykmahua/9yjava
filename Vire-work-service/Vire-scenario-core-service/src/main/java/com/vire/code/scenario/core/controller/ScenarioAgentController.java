/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioAgentGenerateForm;
import com.vire.code.scenario.core.service.IScenarioAgentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "仿真想定Agent服务", value = "仿真想定Agent服务")
@RequestMapping("/scenario-agent")
@Validated
public class ScenarioAgentController {

    @Autowired
    private IScenarioAgentService scenarioAgentService;

    @PostMapping("/generate")
    @ApiOperation(value = "生成")
    public Result<?> generate(@RequestBody ScenarioAgentGenerateForm form) {
        scenarioAgentService.generate(form.getScenarioId(), form.getPrompt());
        return Result.success();
    }

}
