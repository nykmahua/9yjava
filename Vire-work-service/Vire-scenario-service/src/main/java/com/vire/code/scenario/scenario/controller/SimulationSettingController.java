package com.vire.code.scenario.scenario.controller;

import com.vire.code.scenario.scenario.entity.form.SetSimParamSettingReq;
import com.vire.code.scenario.scenario.entity.form.SimulationSettingEditForm;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.vo.SimParamSettingVo;
import com.vire.code.scenario.scenario.entity.vo.SimulationSettingVo;
import com.vire.code.scenario.scenario.service.ISimulationSettingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 想定配置
 *
 * @author lmj@vire.cn
 * @date 2024-08-16 10:47:16
 */
@RestController
@Api(tags = "想定配置", value = "想定配置")
@RequestMapping("/simulation-setting")
public class SimulationSettingController {
    @Autowired
    private ISimulationSettingService simulationSettingService;

    /**
     * 废弃接口，查询仿真配置信息
     */
    @ApiOperation(value = "废弃接口,查询仿真配置信息", hidden = true)
    @GetMapping("/info/{scenarioId}")
    public Result<SimulationSettingVo> info(@RequestParam String scenarioEditId,
                                            @PathVariable Long scenarioId) {
        SimulationSettingVo info = simulationSettingService.info(scenarioEditId);
        return Result.success(info);
    }

    /**
     * 废弃接口，修改仿真配置信息
     */
    @ApiOperation(value = "废弃接口,修改仿真配置信息", hidden = true)
    @PostMapping("/edit")
    public Result<String> edit(@Validated @RequestBody SimulationSettingEditForm settingEditForm) {
        simulationSettingService.set(settingEditForm);
        return Result.success("修改成功");
    }


    /**
     * 查询仿真配置信息新
     */
    @ApiOperation(value = "查询仿真配置信息新")
    @GetMapping("/getSimParamSetting")
    public Result<SimParamSettingVo> info(@RequestParam String scenarioEditId) {
        SimParamSettingVo info = simulationSettingService.getSimParamSetting(scenarioEditId);
        return Result.success(info);
    }

    /**
     * 修改仿真配置信息新
     */
    @ApiOperation(value = "修改仿真配置信息新")
    @PostMapping("/setSimParamSetting")
    public Result<String> setSimParamSetting(@Validated @RequestBody SetSimParamSettingReq req) {
        simulationSettingService.setSimParamSetting(req);
        return Result.success("修改成功");
    }

}
