package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.model.SysEnvSetting;
import com.vire.code.scenario.scenario.service.ISysEnvSettingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 案例库
 * </p>
 *
 * @author vire
 * @date 2024-06-13 18:07:46
 */
@RestController
@Api(tags = "数据缓存", value = "数据缓存")
@RequestMapping("/sysEnvSetting")
public class SysEnvSettingController {

    @Autowired
    private ISysEnvSettingService sysEnvSettingService;


    /**
     * 查询
     */
    @ApiOperation(value = "多个id查询想定", notes = "多个id查询想定")
    @GetMapping("/query")
    public Result<SysEnvSetting> listByIds(@RequestParam String scenarioId) {
        SysEnvSetting scenarios = sysEnvSettingService.qury(scenarioId);
        return Result.success(scenarios);
    }


    /**
     * 新增或修改
     */
    @ApiOperation(value = "新增或修改", notes = "新增或修改")
    @PostMapping("/addOrUpdate")
    public Result add(@RequestBody  SysEnvSetting data) {

         sysEnvSettingService.addOrUpdate(data);
        return Result.success();
    }

}
