package com.vire.code.scenario.scenario.controller;

import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.SetAerItemReq;
import com.vire.code.scenario.scenario.entity.form.SetEventCsvItemReq;
import com.vire.code.scenario.scenario.entity.form.SetEventItemReq;
import com.vire.code.scenario.scenario.entity.vo.EventListVo;
import com.vire.code.scenario.scenario.entity.vo.EventSettingVo;
import com.vire.code.scenario.scenario.entity.vo.GetAerItemResp;
import com.vire.code.scenario.scenario.entity.vo.GetEventCsvItemResp;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/9 14:38
 */
@RestController
@RequestMapping("/event")
@Api(value = "事件输出", tags = "事件输出")
public class EventController {

    @ApiOperation("获取事件列表")
    @GetMapping("/getEventList")
    public Result<EventListVo> getEventList(@RequestParam String scenarioEditId,
                                            @RequestParam String filePath) {
        String res = ScenarioNativeUtil.getInstance().GetEventList(ScenarioCacheUtil.getNativeId(scenarioEditId), filePath);
        EventListVo vo = LibResultUtil.handleObject(res, EventListVo.class);
        return Result.success(vo);
    }

    @ApiOperation("获取事件输出设置列表")
    @GetMapping("/getEventSetting")
    public Result<List<EventSettingVo>> getEventSetting(@RequestParam String scenarioEditId,
                                                        @RequestParam String filePath) {
        String res = ScenarioNativeUtil.getInstance().GetEventSetting(ScenarioCacheUtil.getNativeId(scenarioEditId), filePath);
        List<EventSettingVo> voList = LibResultUtil.handleList(res, EventSettingVo.class);
        return Result.success(voList);
    }


    @ApiOperation("事件输出设置")
    @PostMapping("/setEventItem")
    public Result<String> setEventItem(@Validated @RequestBody SetEventItemReq req) {
        String jsonStr = JacksonUtil.toJsonStr(req);
        String res = ScenarioNativeUtil.getInstance().SetEventItem(ScenarioCacheUtil.getNativeId(req.getScenarioEditId()), jsonStr);
        LibResultUtil.validate(res);
        return Result.success("成功");
    }

    @ApiOperation("获取事件输出类型")
    @GetMapping("/getEventCsvItem")
    public Result<GetEventCsvItemResp> getEventCsvItem(@RequestParam String scenarioEditId) {
        String res = ScenarioNativeUtil.getInstance().GetEventCSVItem(ScenarioCacheUtil.getNativeId(scenarioEditId));
        GetEventCsvItemResp resp = LibResultUtil.handleObject(res, GetEventCsvItemResp.class);
        return Result.success(resp);
    }

    @ApiOperation("设置事件输出类型")
    @PostMapping("/setEventCsvItem")
    public Result<String> setEventCsvItem(@Validated @RequestBody SetEventCsvItemReq req) {
        String jsonStr = JacksonUtil.toJsonStr(req);
        String res = ScenarioNativeUtil.getInstance().SetEventCSVItem(ScenarioCacheUtil.getNativeId(req.getScenarioEditId()), jsonStr);
        LibResultUtil.validate(res);
        return Result.success("成功");
    }

    @ApiOperation("获取回放配置")
    @GetMapping("/getAerItem")
    public Result<GetAerItemResp> getAerItem(@RequestParam String scenarioEditId) {
        String res = ScenarioNativeUtil.getInstance().GetAerItem(ScenarioCacheUtil.getNativeId(scenarioEditId));
        GetAerItemResp resp = LibResultUtil.handleObject(res, GetAerItemResp.class);
        return Result.success(resp);
    }

    @ApiOperation("设置回放配置")
    @PostMapping("/setAerItem")
    public Result<String> setAerItem(@Validated @RequestBody SetAerItemReq req) {
        String jsonStr = JacksonUtil.toJsonStr(req);
        String res = ScenarioNativeUtil.getInstance().SetAerItem(ScenarioCacheUtil.getNativeId(req.getScenarioEditId()), jsonStr);
        LibResultUtil.validate(res);
        return Result.success("成功");
    }

}
