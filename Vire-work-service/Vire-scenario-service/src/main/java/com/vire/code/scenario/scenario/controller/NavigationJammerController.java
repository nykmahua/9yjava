package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.NavigationJammerParameterReqForm;
import com.vire.code.scenario.scenario.entity.form.NavigationJammerParameterSaveForm;
import com.vire.code.scenario.scenario.entity.vo.NavigationJammerParameterVo;
import com.vire.code.scenario.scenario.service.NavigationJammerParameterService;
import com.vire.code.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/navigationJammer")
public class NavigationJammerController {

    @Autowired
    private NavigationJammerParameterService navigationJammerParameterService;

    @PostMapping("/info")
    public Result<NavigationJammerParameterVo> info(@Validated @RequestBody NavigationJammerParameterReqForm req, @RequestParam(required = false) String scenarioEditId) {
        if (StringUtils.isNotEmpty(scenarioEditId)) {
            req.setScenarioEditId(scenarioEditId);
        }
        return Result.success(navigationJammerParameterService.info(req));
    }

    @PostMapping("/save")
    public Result<?> save(@Validated @RequestBody NavigationJammerParameterSaveForm saveForm, @RequestParam(required = false) String scenarioEditId) {
        if (StringUtils.isNotEmpty(scenarioEditId)) {
            saveForm.setScenarioEditId(scenarioEditId);
        }
        navigationJammerParameterService.save(saveForm);
        return Result.success();
    }

}
