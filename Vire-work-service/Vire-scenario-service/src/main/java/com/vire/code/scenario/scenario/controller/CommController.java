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
 * @since 2024/12/30 15:55
 */
@RestController
@Api(tags = "通信编辑", value = "通信编辑")
@RequestMapping("/comm")
public class CommController {

    @ApiOperation(value = "内部链接获取-平台实例")
    @PostMapping("/getPlatInternalLink")
    public Result<JsonNode> getPlatInternalLink(@Validated @RequestBody GetPlatInternalLinkPara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().GetPlatInternalLink(nativeId, jsonStr);
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }


    @ApiOperation(value = "内部链接编辑-平台实例")
    @PostMapping("/editPlatInsInternalLinkPara")
    public Result<String> editPlatInsInternalLinkPara(@Validated @RequestBody EditPlatInsInternalLinkPara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().EditPlatInsInternalLink(nativeId, jsonStr);
        LibResultUtil.validate(res);
        return Result.success("编辑成功");
    }


    @ApiOperation(value = "内部链接编辑-平台类型")
    @PostMapping("/editPlatTypeInternalLink")
    public Result<String> editPlatTypeInternalLink(@Validated @RequestBody EditPlatTypeInternalLinkPara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().EditPlatTypeInternalLink(nativeId, jsonStr);
        LibResultUtil.validate(res);
        return Result.success("编辑成功");
    }

    @ApiOperation(value = "外部链接获取-平台")
    @PostMapping("/getPlatExternalLink")
    public Result<JsonNode> getPlatExternalLink(@Validated @RequestBody GetPlatExternalLinkPara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().GetPlatExternalLink(nativeId, jsonStr);
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

    @ApiOperation(value = "外部链接编辑-平台")
    @PostMapping("/editPlatExternalLink")
    public Result<String> editPlatExternalLink(@Validated @RequestBody EditPlatExternalLinkPara para) {
        String jsonStr = JacksonUtil.toJsonStr(para);
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().EditPlatExternalLink(nativeId, jsonStr);
        LibResultUtil.validate(res);
        return Result.success("编辑成功");
    }



}
