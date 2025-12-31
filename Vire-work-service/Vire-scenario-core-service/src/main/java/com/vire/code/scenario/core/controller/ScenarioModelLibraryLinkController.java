package com.vire.code.scenario.core.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.scenario.ScenarioModelLibraryLinkAddForm;
import com.vire.code.scenario.core.service.IScenarioModelLibraryLinkService;
import io.swagger.annotations.Api;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;


/**
 * <p>
 * 想定关联模型库表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-29 10:48:46
 */
@RestController
@Api(tags = "想定关联模型库表服务", value = "想定关联模型库表服务")
@RequestMapping("/scenario-model-library-link")
@Validated
public class ScenarioModelLibraryLinkController {

    @Resource
    private IScenarioModelLibraryLinkService scenarioModelLibraryLinkService;

    @PostMapping
    public Result<Void> save(@Valid @RequestBody ScenarioModelLibraryLinkAddForm scenarioModelLibraryLinkAddForm) {
        scenarioModelLibraryLinkService.save(scenarioModelLibraryLinkAddForm);
        return Result.success();
    }
}
