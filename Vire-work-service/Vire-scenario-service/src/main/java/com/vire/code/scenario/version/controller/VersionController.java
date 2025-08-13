package com.vire.code.scenario.version.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.version.entity.form.ScenarioVersionCreateRequest;
import com.vire.code.scenario.version.entity.form.ScenarioVersionSwitchRequest;
import com.vire.code.scenario.version.entity.vo.ScenarioVersionGetResp;
import com.vire.code.scenario.version.service.VersionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/vcs")
@Api(value = "版本管理服务", tags = "版本管理服务")
public class VersionController {

    @Autowired
    private VersionService versionService;

    @ApiOperation(value = "想定版本列表")
    @GetMapping(value = "/scenario/{scenarioId}/versions")
    public Result<List<ScenarioVersionGetResp>> getScenarioVersions(@PathVariable long scenarioId) {
        List<ScenarioVersionGetResp> versions = versionService.getScenarioVersions(scenarioId);
        return Result.success(versions);
    }

    @ApiOperation(value = "想定版本创建")
    @PostMapping("/scenario/{scenarioId}/version")
    public Result<Void> createScenarioVersion(@PathVariable long scenarioId, @RequestBody ScenarioVersionCreateRequest request) {
        versionService.createScenarioVersion(scenarioId, request);
        return Result.success();
    }

    @ApiOperation(value = "想定版本切换")
    @PutMapping("/scenario/{scenarioId}/version")
    public Result<Void> switchScenarioVersion(@PathVariable long scenarioId, @RequestBody ScenarioVersionSwitchRequest request) {
        versionService.switchScenarioVersion(scenarioId, request);
        return Result.success();
    }

    @ApiOperation(value = "版本删除")
    @DeleteMapping("/{versionId}")
    public Result<Void> removeScenarioVersion(@PathVariable long versionId) {
        versionService.removeScenarioVersion(versionId);
        return Result.success();
    }

}
