package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.DSConfigModifyRequest;
import com.vire.code.scenario.scenario.entity.form.DSNodeCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DSNodeModifyRequest;
import com.vire.code.scenario.scenario.entity.vo.DSConfigVo;
import com.vire.code.scenario.scenario.entity.vo.DSNodeVo;
import com.vire.code.scenario.scenario.service.IDistributedSimulationConfigService;
import com.vire.code.scenario.scenario.service.IDistributedSimulationNodeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@Api(tags = "分布式仿真配置", value = "分布式仿真配置")
@RequestMapping("/ds-config")
public class DSConfigController {

    @Autowired
    private IDistributedSimulationConfigService dsConfigService;

    @Autowired
    private IDistributedSimulationNodeService dsNodeService;

    @GetMapping
    @ApiOperation(value = "获取配置", notes = "根据想定ID获取分布式仿真配置")
    public Result<DSConfigVo> getConfig(
            @ApiParam(value = "想定ID") @RequestParam(required = true)
            long scenarioId,
            @ApiParam(value = "启动文件") @RequestParam(required = true)
            String startupFile

    ) {
        DSConfigVo config = dsConfigService.getConfig(scenarioId, startupFile);
        return Result.success(config);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改配置")
    public Result<?> modifyConfig(
            @ApiParam(value = "配置ID") @PathVariable long id,
            @RequestBody DSConfigModifyRequest request) {
        dsConfigService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除配置")
    public Result<?> removeConfig(
            @ApiParam(value = "配置ID") @PathVariable long id) {
        dsConfigService.remove(id);
        return Result.success();
    }

    @PostMapping("/{id}/node")
    @ApiOperation(value = "新增节点")
    public Result<?> createNode(
            @ApiParam(value = "配置ID") @PathVariable long id,
            @RequestBody DSNodeCreateRequest request) {
        dsNodeService.create(id, request);
        return Result.success();
    }

    @PutMapping("/{id}/node/{nodeId}")
    @ApiOperation(value = "修改节点")
    public Result<?> modifyNode(
            @ApiParam(value = "配置ID") @PathVariable long id,
            @ApiParam(value = "节点ID") @PathVariable long nodeId,
            @RequestBody DSNodeModifyRequest request) {
        dsNodeService.modify(nodeId, request);
        return Result.success();
    }

    @DeleteMapping("/{id}/node/{nodeId}")
    @ApiOperation(value = "删除节点")
    public Result<?> removeNode(
            @ApiParam(value = "配置ID") @PathVariable long id,
            @ApiParam(value = "节点ID") @PathVariable long nodeId) {
        dsNodeService.remove(nodeId);
        return Result.success();
    }

    @PostMapping("/{id}/dispatch-scenario")
    @ApiOperation(value = "下发想定")
    public Result<?> dispatchScenario(
            @ApiParam(value = "配置ID") @PathVariable long id) throws IOException {
        dsConfigService.dispatchScenario(id);
        return Result.success();
    }

    @PostMapping("/engine-url")
    @ApiOperation(value = "获取引擎地址")
    public Result<String> getEngineUrl(
            @ApiParam(value = "想定ID") @RequestParam long scenarioId
    ) {
        String engineUrl = dsConfigService.getEngineUrl(scenarioId);
        return Result.success(engineUrl);
    }

    @PostMapping("/node")
    @ApiOperation(value = "获取节点信息")
    public Result<DSNodeVo> getNode(
            @ApiParam(value = "想定ID") @RequestParam long scenarioId
    ) {
        DSNodeVo node = dsConfigService.getNode(scenarioId);
        return Result.success(node);
    }

}
