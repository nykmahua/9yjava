package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.*;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentVO;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/scenario-platform-component")
@Validated
@Api(value = "想定平台组件-新", tags = "想定平台组件-新")
public class ScenarioPlatformComponentController {

    @Resource
    private IScenarioPlatformComponentService platformComponentService;

    @GetMapping
    @ApiOperation(value = "查询平台组件信息")
    public Result<ScenarioPlatformComponentInfoVO> list(ScenarioPlatformComponentParamSearchForm platformComponentSearchForm) {
        return Result.success(platformComponentService.selectPlatformComponentList(platformComponentSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存平台组件")
    public Result<Void> save(@Valid @RequestBody ScenarioPlatformComponentAddForm platformComponentAddForm) {
        platformComponentService.addPlatformComponent(platformComponentAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "编辑平台组件")
    public Result<Void> edit(@Valid @RequestBody ScenarioPlatformComponentEditForm platformComponentEditForm) {
        platformComponentService.editPlatformComponent(platformComponentEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除平台组件")
    public Result<Void> delete(@Valid @RequestBody ScenarioPlatformComponentDeleteForm scenarioPlatformComponentDeleteForm) {
        platformComponentService.deletePlatformComponent(scenarioPlatformComponentDeleteForm);
        return Result.success();
    }

    @GetMapping("get-platform-comm")
    @ApiOperation(value = "查询平台通信设备组件")
    public Result<List<ScenarioPlatformComponentVO>> getPlatformComm(ScenarioPlatformComponentSearchForm platformComponentSearchForm) {
        return Result.success(platformComponentService.getPlatformComm(platformComponentSearchForm));
    }
}
