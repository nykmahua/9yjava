package com.vire.code.scenario.core.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigDeleteRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigSearchRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioNetworkConfig;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkConfigInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkConfigVO;
import com.vire.code.scenario.core.service.IScenarioNetworkConfigService;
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
 * 想定网络配置表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 10:42:19
 */
@RestController
@Api(tags = "想定网络配置表服务", value = "想定网络配置表服务")
@RequestMapping("/scenario-network-config")
@Validated
public class ScenarioNetworkConfigController {

    @Resource
    private IScenarioNetworkConfigService scenarioNetworkConfigService;

    @GetMapping
    @ApiOperation(value = "获取想定网络配置表列表")
    public Result<List<ScenarioNetworkConfigVO>> list(ScenarioNetworkConfigSearchRequest searchRequest) {
        List<ScenarioNetworkConfigVO> scenarioNetworkConfigList = scenarioNetworkConfigService.list(searchRequest);
        return Result.success(scenarioNetworkConfigList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取想定网络配置表")
    public Result<ScenarioNetworkConfigInfoVO> getInfo(@ApiParam(value = "想定网络配置表ID") @RequestParam(value = "id") Long id) {
        ScenarioNetworkConfigInfoVO scenarioNetworkConfig = scenarioNetworkConfigService.getInfo(id);
        return Result.success(scenarioNetworkConfig);
    }

    @PostMapping
    @ApiOperation(value = "创建想定网络配置表")
    public Result<Long> create(@Valid @RequestBody ScenarioNetworkConfigSaveRequest saveRequest) {
        return Result.success( scenarioNetworkConfigService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改想定网络配置表")
    public Result<?> update(@Valid @RequestBody ScenarioNetworkConfigEditRequest editRequest) {
        scenarioNetworkConfigService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除想定网络配置表")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        scenarioNetworkConfigService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除想定网络配置表")
    public Result<?> deleteBatch(@Valid @RequestBody ScenarioNetworkConfigDeleteRequest deleteRequest) {
        scenarioNetworkConfigService.deleteBatch(deleteRequest);
        return Result.success();
    }

}
