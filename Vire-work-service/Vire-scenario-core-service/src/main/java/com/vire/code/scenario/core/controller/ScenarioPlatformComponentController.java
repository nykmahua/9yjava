package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformComponentSearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.platform.PlatformComponentInfoVO;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/platform-component")
@Validated
@Api(value = "想定平台组件-新", tags = "想定平台组件-新")
public class ScenarioPlatformComponentController {

    @Resource
    private IScenarioPlatformComponentService platformComponentService;

    @GetMapping
    @ApiOperation(value = "查询平台组件信息")
    public Result<PlatformComponentInfoVO> list(PlatformComponentSearchForm platformComponentSearchForm) {
        return Result.success(platformComponentService.selectPlatformComponentList(platformComponentSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存平台组件")
    public Result<Void> save(@Valid @RequestBody PlatformComponentAddForm platformComponentAddForm) {
        platformComponentService.addPlatformComponent(platformComponentAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "编辑平台组件")
    public Result<Void> edit(@Valid @RequestBody PlatformComponentEditForm platformComponentEditForm) {
        platformComponentService.editPlatformComponent(platformComponentEditForm);
        return Result.success();
    }
}
