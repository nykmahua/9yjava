package com.vire.code.scenario.scenario.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/31 9:59
 */
@RestController
@Api(tags = "通信网络编辑", value = "通信网络编辑")
@RequestMapping("/comm-network")
public class CommNetworkController {


    @ApiOperation(value = "获取通信网络配置")
    @GetMapping("/getCommNetConfig")
    public Result<JsonNode> getCommNetConfig(@RequestParam String scenarioEditId) {
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String res = ScenarioNativeUtil.getInstance().GetCommNetConfig(nativeId);
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

    @ApiOperation(value = "添加通信网络")
    @PostMapping("/addNetwork")
    public Result<String> addNetwork(@Validated @RequestBody AddNetworkPara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().AddNetwork(nativeId, jsonStr);
        LibResultUtil.validate(res);
        return Result.success("添加成功");
    }

    @ApiOperation(value = "删除通信网络")
    @PostMapping("/deleteNetwork")
    public Result<String> deleteNetwork(@Validated @RequestBody DeleteNetworkPara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().DeleteNetwork(nativeId, jsonStr);
        LibResultUtil.validate(res);
        return Result.success("删除成功");
    }


    @ApiOperation(value = "添加通信网络设备")
    @PostMapping("/addCommDevice")
    public Result<String> addCommDevice(@Validated @RequestBody AddCommDevicePara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String jsonStr = JacksonUtil.toJsonStr(para);
        String res = ScenarioNativeUtil.getInstance().AddCommDevice(nativeId, jsonStr);
        LibResultUtil.validate(res);
        return Result.success("添加成功");
    }

    @ApiOperation(value = "删除通信网络设备")
    @PostMapping("/deleteCommDevice")
    public Result<String> deleteCommDevice(@Validated @RequestBody DeleteCommDevicePara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().DeleteCommDevice(nativeId, para.getPlatName(),
                para.getCommName(), para.getNetwork());
        LibResultUtil.validate(res);
        return Result.success("删除成功");
    }


    @ApiOperation(value = "删除通信设备中的组网")
    @PostMapping("/deleteCommNetwork")
    public Result<String> deleteCommNetwork(@Validated @RequestBody DeleteCommNetwork para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().DeleteCommNetwork(nativeId, para.getPlatName(),
                para.getCommName(), para.getNetwork());
        LibResultUtil.validate(res);
        return Result.success("删除成功");
    }


}
