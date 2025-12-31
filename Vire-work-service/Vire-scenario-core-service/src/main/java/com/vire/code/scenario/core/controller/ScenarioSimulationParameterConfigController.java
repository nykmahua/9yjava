package com.vire.code.scenario.core.controller;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.scenario.SimulationEventItemAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.SimulationGeneralAddForm;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.ScenarioSimulationParameterConfigInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.SimulationEventSettingVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.SimulationEventVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.SimulationGeneralSettingVO;
import com.vire.code.scenario.core.service.IScenarioSimulationParameterConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 想定仿真参数配置表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-29 12:03:25
 */
@RestController
@Api(tags = "想定仿真参数配置表服务", value = "想定仿真参数配置表服务")
@RequestMapping("/scenario-simulation-parameter-config")
public class ScenarioSimulationParameterConfigController {

    @Resource
    private IScenarioSimulationParameterConfigService scenarioSimulationParameterConfigService;

    @GetMapping("/get-config-info")
    @ApiOperation(value = "获取事件详情")
    public Result<ScenarioSimulationParameterConfigInfoVO> getSimulationParameterConfigInfo(@RequestParam(value = "scenarioId")Long scenarioId) {
        return Result.success(scenarioSimulationParameterConfigService.getSimulationParameterConfigInfo(scenarioId));
    }

    @GetMapping("/get-event-setting")
    @ApiOperation(value = "获取事件设置")
    public Result<List<SimulationEventSettingVO>> getEventSetting(@RequestParam(value = "scenarioId")Long scenarioId) throws JsonProcessingException {
        return Result.success(scenarioSimulationParameterConfigService.getEventSetting(scenarioId));
    }

    @GetMapping("/get-event-list")
    @ApiOperation(value = "获取事件列表")
    public Result<SimulationEventVO> getEventList(@RequestParam(value = "scenarioId")Long scenarioId) throws JsonProcessingException {
        return Result.success(scenarioSimulationParameterConfigService.getEventList(scenarioId));
    }

    @GetMapping("/get-general-setting")
    @ApiOperation(value = "获取通用参数")
    public Result<SimulationGeneralSettingVO> getGeneralSetting(@RequestParam(value = "scenarioId")Long scenarioId) throws JsonProcessingException {
        return Result.success(scenarioSimulationParameterConfigService.getGeneralSetting(scenarioId));
    }

    @PostMapping("/update-general-setting")
    @ApiOperation(value = "保存事件")
    public Result<Void> updateGeneralSetting(@RequestBody SimulationGeneralAddForm simulationGeneralAddForm) {
        scenarioSimulationParameterConfigService.updateGeneralSetting(simulationGeneralAddForm);
        return Result.success();
    }

    @PostMapping
    @ApiOperation(value = "保存事件")
    public Result<Void> save(@RequestBody SimulationEventItemAddForm simulationEventItemAddForm) {
        scenarioSimulationParameterConfigService.save(simulationEventItemAddForm);
        return Result.success();
    }

}
