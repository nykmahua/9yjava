package com.vire.code.scenario.scenario.controller;

import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.SetEnvironmentParamReq;
import com.vire.code.scenario.scenario.entity.vo.EnvironmentParamVo;
import com.vire.code.scenario.scenario.service.IEnvironmentalService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/19 11:41
 */
@RestController
@Api(value = "环境参数", tags = "环境参数")
public class EnvironmentController {

    @Resource
    private IEnvironmentalService environmentalService;

    @ApiOperation("获取环境参数设置")
    @GetMapping("/getEnvironmentParam")
    public Result<EnvironmentParamVo> getEnvironmentParam(@RequestParam String scenarioEditId) {
//        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
//        String s = ScenarioNativeUtil.getInstance().GetEnvironmentParam(nativeId);
//        EnvironmentParamVo vo = LibResultUtil.handleObject(s, EnvironmentParamVo.class);
        EnvironmentParamVo vo = environmentalService.getEnvironmental(scenarioEditId);
        return Result.success(vo);
    }

    @ApiOperation("环境参数设置")
    @PostMapping("/setEnvironmentParam")
    public Result<String> setEnvironmentParam(@Validated @RequestBody SetEnvironmentParamReq req) {
        environmentalService.saveEnvironment(req);


//        int nativeId = ScenarioCacheUtil.getNativeId(req.getScenarioEditId());
//        String s = ScenarioNativeUtil.getInstance().SetEnvironmentParam(nativeId, JacksonUtil.toJsonStr(req.getParamList()));
//        LibResultUtil.validate(s);
        return Result.success("设置成功");
    }

}
