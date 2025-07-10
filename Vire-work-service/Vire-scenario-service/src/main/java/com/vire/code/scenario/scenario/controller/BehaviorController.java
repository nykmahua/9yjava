package com.vire.code.scenario.scenario.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.BehaviorNodeAllListVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformBehaviorTreeVo;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/28 9:10
 */
@Slf4j
@Api(value = "行为编辑", tags = "行为编辑")
@RestController
@RequestMapping("/behavior")
public class BehaviorController {

    @ApiOperation(value = "获取所有行为节点及参数")
    @GetMapping("/getBehaviorNodesParam")
    public Result<List<BehaviorNodeAllListVo>> getBehaviorNodesParam(@RequestParam String scenarioEditId) {
        String res = ScenarioNativeUtil.getInstance().GetBehaviorNodesParam(ScenarioCacheUtil.getNativeId(scenarioEditId));
        List<BehaviorNodeAllListVo> list = LibResultUtil.handleList(res, BehaviorNodeAllListVo.class);
        return Result.success(list);
    }

    /**
     * 获取平台行为树
     */
    @ApiOperation(value = "获取平台行为树", notes = "获取平台行为树")
    @GetMapping("/getPlatformBehaviorTree")
    public Result<List<PlatformBehaviorTreeVo>> getPlatformBehaviorTree(@RequestParam String scenarioEditId) {
        String res = ScenarioNativeUtil.getInstance().GetPlatsBehaviorTree((ScenarioCacheUtil.getNativeId(scenarioEditId)));
        List<PlatformBehaviorTreeVo> list = LibResultUtil.handleList(res, PlatformBehaviorTreeVo.class);
        return Result.success(list);
    }

    /**
     * 编辑行为节点参数
     */
    @ApiOperation(value = "编辑行为节点参数", notes = "编辑行为节点参数")
    @PostMapping("/editBehaviorNodesScript")
    public Result<String> editBehaviorNodesScript(@Validated @RequestBody EditBehaviorNodeScriptPara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        String res = ScenarioNativeUtil.getInstance().EditBehaviorNodeScript(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), jsonStr);
        LibResultUtil.validate(res);
        return Result.success("编辑成功");
    }

    /**
     * 编辑行为节点参数(LC)
     */
    @ApiOperation(value = "编辑行为节点参数(LC)", notes = "编辑行为节点参数(LC)")
    @PostMapping("/editBehaviorNodesScriptLC")
    public Result<String> editBehaviorNodesScriptLC(@Validated @RequestBody EditBehaviorNodeScriptPara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        String res = ScenarioNativeUtil.getInstance().EditBehaviorNodeScriptLC(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), jsonStr);
        LibResultUtil.validate(res);
        return Result.success("编辑成功");
    }


    /**
     * 编辑平台的行为树
     */
    @ApiOperation(value = "编辑平台的行为树", notes = "编辑平台的行为树")
    @PostMapping("/editSinglePlatBehaviorTree")
    public Result<String> editSinglePlatBehaviorTree(@Validated @RequestBody EditSinglePlatBehaviorTreePara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        String res = ScenarioNativeUtil.getInstance().EditSinglePlatBehaviorTree(ScenarioCacheUtil.getNativeId(para.getScenarioEditId()), jsonStr);
        LibResultUtil.validate(res);
        return Result.success("编辑成功");
    }

    /**
     * 获取行为库数据
     */
    @ApiOperation(value = "获取行为库数据", notes = "获取行为库数据")
    @GetMapping("/getBehaviorLibData")
    public Result<JsonNode> getBehaviorLibData(@RequestParam String scenarioEditId) {
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String res = ScenarioNativeUtil.getInstance().GetBehaviorLibData(nativeId);
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

    /**
     * 编辑脚本中的全局行为树
     */
    @ApiOperation(value = "编辑脚本中的全局行为树", notes = "编辑脚本中的全局行为树")
    @PostMapping("/editGlobalBTree")
    public Result<String> editGlobalBTree(@Validated @RequestBody EditGlobalBTreePara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().EditGlobalBTree(nativeId, jsonStr);
        LibResultUtil.validate(res);
        return Result.success("编辑成功");
    }

    /**
     * 给平台添加行为树（处理器）
     */
    @ApiOperation(value = "给平台添加行为树（处理器）", notes = "给平台添加行为树（处理器）")
    @PostMapping("/addProcessor")
    public Result<String> addProcessor(@Validated @RequestBody AddProcessorPara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().AddProcessor(nativeId, para.getPlatName(), para.getProcName(), para.getProcTypeName());
        LibResultUtil.validate(res);
        return Result.success("添加成功");
    }

    /**
     * 删除平台行为树（处理器）
     */
    @ApiOperation(value = "删除平台行为树（处理器）", notes = "删除平台行为树（处理器）")
    @PostMapping("/deleteProcessor")
    public Result<String> deleteProcessor(@Validated @RequestBody DeleteProcessorPara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().DeleteProcessor(nativeId, para.getPlatName(), para.getProcName());
        LibResultUtil.validate(res);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "获取平台处理器节点参数")
    @GetMapping(value = "/getPlatBNodeParam")
    public Result<JsonNode> getPlatBNodeParam(@RequestParam String scenarioEditId, @RequestParam String platName, @RequestParam String procName, @RequestParam String nodeName) {
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String res = ScenarioNativeUtil.getInstance().GetPlatBNodeParam(nativeId, platName, procName, nodeName);
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

}
