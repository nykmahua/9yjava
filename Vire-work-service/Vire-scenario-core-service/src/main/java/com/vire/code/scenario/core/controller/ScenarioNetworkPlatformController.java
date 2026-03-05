package com.vire.code.scenario.core.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformDeleteRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformSearchRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioNetworkPlatform;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkPlatformInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkPlatformVO;
import com.vire.code.scenario.core.service.IScenarioNetworkPlatformService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 想定网络平台设备表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 10:42:20
 */
@RestController
@Api(tags = "想定网络平台设备表服务", value = "想定网络平台设备表服务")
@RequestMapping("/scenario-network-platform")
@Validated
public class ScenarioNetworkPlatformController {

    @Resource
    private IScenarioNetworkPlatformService scenarioNetworkPlatformService;

    @GetMapping
    @ApiOperation(value = "获取想定网络平台设备表列表")
    public Result<List<ScenarioNetworkPlatformVO>> list(ScenarioNetworkPlatformSearchRequest searchRequest) {
        List<ScenarioNetworkPlatformVO> scenarioNetworkPlatformList = scenarioNetworkPlatformService.list(searchRequest);
        return Result.success(scenarioNetworkPlatformList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取想定网络平台设备表")
    public Result<ScenarioNetworkPlatformInfoVO> getInfo(@ApiParam(value = "想定网络平台设备表ID") @RequestParam(value = "id") Long id) {
        ScenarioNetworkPlatformInfoVO scenarioNetworkPlatform = scenarioNetworkPlatformService.getInfo(id);
        return Result.success(scenarioNetworkPlatform);
    }

    @PostMapping
    @ApiOperation(value = "创建想定网络平台设备表")
    public Result<Long> create(@Valid @RequestBody ScenarioNetworkPlatformSaveRequest saveRequest) {
        return Result.success( scenarioNetworkPlatformService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改想定网络平台设备表")
    public Result<?> update(@Valid @RequestBody ScenarioNetworkPlatformEditRequest editRequest) {
        scenarioNetworkPlatformService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除想定网络平台设备表")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        scenarioNetworkPlatformService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除想定网络平台设备表")
    public Result<?> deleteBatch(@Valid @RequestBody ScenarioNetworkPlatformDeleteRequest deleteRequest) {
        scenarioNetworkPlatformService.deleteBatch(deleteRequest);
        return Result.success();
    }

}
