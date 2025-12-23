package com.vire.code.scenario.core.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentValueAddForm;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentValueService;
import io.swagger.annotations.Api;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@Api(tags = "平台组件属性值服务", value = "平台组件属性值服务")
@RequestMapping("/scenario-platform-component-value")
@Validated
public class ScenarioPlatformComponentValueController {

    @Resource
    private IScenarioPlatformComponentValueService scenarioPlatformComponentValueService;

    @PostMapping
    public Result<Void> save(@Valid @RequestBody ScenarioPlatformComponentValueAddForm platformComponentValueAddForm) {
        scenarioPlatformComponentValueService.savePlatformComponentValue(platformComponentValueAddForm);
        return Result.success();
    }
}
