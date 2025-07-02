package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.AddGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.form.DeleteGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.form.EditGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.vo.GlobalLayerConfigVo;
import com.vire.code.scenario.scenario.service.IGlobalLayerConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(value = "全局图层配置", tags = "全局图层配置")
@RestController
@RequestMapping("/global-layer-config")
public class GlobalLayerConfigController {

    @Resource
    private IGlobalLayerConfigService globalLayerConfigService;

    @ApiOperation("获取配置")
    @GetMapping("/list")
    public Result<List<GlobalLayerConfigVo>> getConfigs() {
        return Result.success(globalLayerConfigService.getConfigs());
    }

    @ApiOperation("新增配置")
    @PostMapping("/addConfig")
    public Result<String> createConfig(@Validated @RequestBody AddGlobalLayerConfigPara para) {
        globalLayerConfigService.createConfig(para);
        return Result.success("新增成功");
    }

    @ApiOperation("编辑配置")
    @PostMapping("/editConfig")
    public Result<String> editConfig(@Validated @RequestBody EditGlobalLayerConfigPara para) {
        globalLayerConfigService.editConfig(para);
        return Result.success("编辑成功");
    }

    @ApiOperation("删除配置")
    @PostMapping("/deleteConfig")
    public Result<String> deleteConfig(@Validated @RequestBody DeleteGlobalLayerConfigPara para) {
        globalLayerConfigService.deleteConfig(para);
        return Result.success("删除成功");
    }

}
