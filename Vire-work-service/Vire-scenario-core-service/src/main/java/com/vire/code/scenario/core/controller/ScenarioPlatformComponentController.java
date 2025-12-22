package com.vire.code.scenario.core.controller;

import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentAddForm;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/platform-component")
@Validated
public class ScenarioPlatformComponentController {

    @Resource
    private IScenarioPlatformComponentService platformComponentService;

    @PostMapping
    public void save(PlatformComponentAddForm platformComponentAddForm) {
        platformComponentService.addPlatformComponent(platformComponentAddForm);
    }
}
