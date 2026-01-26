package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.*;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformBaseVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentTypeVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformVO;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/scenario-platform")
@Validated
@Api(value = "想定平台-新", tags = "想定平台-新")
public class ScenarioPlatformController {

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @GetMapping
    @ApiOperation(value = "获取平台列表")
    public Result<List<ScenarioPlatformVO>> list(ScenarioPlatformSearchForm platformSearchForm) {
        return Result.success(scenarioPlatformService.selectScenarioPlatformVOList(platformSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存平台")
    public Result<Long> save(@Valid @RequestBody ScenarioPlatformAddForm platformAddForm) {
        Long id = scenarioPlatformService.saveScenarioPlatform(platformAddForm);
        return Result.success(id);
    }

    @PutMapping
    @ApiOperation(value = "修改平台")
    public Result<Void> update(@Valid @RequestBody ScenarioPlatformEditForm platformEditForm) {
        scenarioPlatformService.update(platformEditForm);
        return Result.success();
    }

    @PutMapping("/edit-platform-params")
    @ApiOperation(value = "编辑平台")
    public Result<Void> editPlatformParams(@Valid @RequestBody ScenarioEditPlatformParamForm editPlatformParamForm) throws Exception {
        scenarioPlatformService.editPlatformParams(editPlatformParamForm);
        return Result.success();
    }

    @PutMapping("/edit-platform-route-plan")
    @ApiOperation(value = "编辑平台路径")
    public Result<Void> editPlatformRoutePlan(@Valid @RequestBody ScenarioPlatformRoutePlanEditForm scenarioPlatformRoutePlanEditForm) throws Exception {
        scenarioPlatformService.editPlatformRoutePlan(scenarioPlatformRoutePlanEditForm);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> delete(@Valid @RequestBody ScenarioPlatformDeleteForm scenarioPlatformDeleteForm) {
        scenarioPlatformService.delete(scenarioPlatformDeleteForm);
        return Result.success();
    }

    @PostMapping("/copy")
    @ApiOperation(value = "复制平台")
    public Result<Void> copyPlatform(@Valid @RequestBody ScenarioPlatformCopyForm scenarioPlatformCopyForm) {
        scenarioPlatformService.copyPlatform(scenarioPlatformCopyForm);
        return Result.success();
    }


    @GetMapping("/general-platform-name")
    @ApiOperation(value = "生成平台名称")
    public Result<String> generalPlatformName(@RequestParam(value = "scenarioId") Long scenarioId, @RequestParam(value = "platformType") String platformType) {
        return Result.success(scenarioPlatformService.generalPlatformName(scenarioId, null, platformType));
    }

    @GetMapping("/get-platform-info")
    @ApiOperation(value = "获取平台详细信息")
    public Result<ScenarioPlatformInfoVO> getScenarioInfoVO(Long scenarioId, Long platformId) {
        return Result.success(scenarioPlatformService.getScenarioPlatformInfoVO(scenarioId, platformId));
    }

    @GetMapping("/get-platform-type")
    @ApiOperation(value = "获取平台类型")
    public Result<List<String>> getPlatformType(ScenarioPlatformTypeForm scenarioPlatformTypeForm) {
        return Result.success(scenarioPlatformService.getPlatformType(scenarioPlatformTypeForm));
    }

    @GetMapping("/get-component-type-list")
    @ApiOperation(value = "获取组件类型列表")
    public Result<ScenarioPlatformComponentTypeVO> getComponentTypeList(@RequestParam(value = "scenarioId") Long scenarioId, @RequestParam(value = "platformId", required = false) Long platformId) {
        return Result.success(scenarioPlatformService.getComponentTypeList(scenarioId, platformId));
    }

    @GetMapping("/get-not-allocated-route-plan-platform")
    @ApiOperation(value = "获取未分配路径规划的平台")
    public Result<List<ScenarioPlatformBaseVO>> getNotAllocatedRoutePlanPlatform(@RequestParam(value = "scenarioId") Long scenarioId) {
        return Result.success(scenarioPlatformService.getNotAllocatedRoutePlanPlatform(scenarioId));
    }

    @GetMapping("/get-platform-or-type-parents")
    @ApiOperation(value = "获取平台或平台类型的父级")
    public Result<List<ScenarioPlatformBaseVO>> getPlatformOrTypeParents(@RequestParam(value = "scenarioId") Long scenarioId, @RequestParam(value = "") Long platformId) {
        return Result.success(scenarioPlatformService.getPlatformOrTypeParents(scenarioId, platformId));
    }

}
