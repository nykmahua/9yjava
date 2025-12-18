package com.vire.code.scenario.scenario.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.GetHighlightInfoPara;
import com.vire.code.scenario.scenario.entity.form.GoToDefinitionsPara;
import com.vire.code.scenario.scenario.entity.form.GoToPlatformPara;
import com.vire.code.scenario.scenario.entity.form.GoToTypePara;
import com.vire.code.scenario.scenario.service.IScenarioPlatformService;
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
 * @since 2025/2/7 17:22
 */
@RestController
@Api(tags = "脚本编辑", value = "脚本编辑")
@RequestMapping("/editor")
public class EditorController {

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @ApiOperation(value = "语法高亮获取")
    @PostMapping("/getHighlightInfo")
    public Result<JsonNode> getHighlightInfo(@Validated @RequestBody GetHighlightInfoPara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String jsonStr = JacksonUtil.toJsonStr(para);
        String res = ScenarioNativeUtil.getInstance().GetHighlightInfo(nativeId, jsonStr);
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

    @ApiOperation(value = "转到定义")
    @PostMapping("/goToDefinitions")
    public Result<JsonNode> goToDefinitions(@Validated @RequestBody GoToDefinitionsPara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String jsonStr = JacksonUtil.toJsonStr(para);
        String res = ScenarioNativeUtil.getInstance().GoToDefinitions(nativeId, jsonStr);
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

    @ApiOperation(value = "转到平台")
    @PostMapping("/goToPlatform")
    public Result<JsonNode> goToPlatform(@Validated @RequestBody GoToPlatformPara para) {
//        return Result.success(scenarioPlatformService.goToPlatformScript(para));
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String jsonStr = JacksonUtil.toJsonStr(para);
        String res = ScenarioNativeUtil.getInstance().GoToPlatform(nativeId, jsonStr);
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

    @ApiOperation(value = "转到类型")
    @PostMapping("/goToType")
    public Result<JsonNode> goToType(@Validated @RequestBody GoToTypePara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String jsonStr = JacksonUtil.toJsonStr(para);
        String res = ScenarioNativeUtil.getInstance().GoToType(nativeId, jsonStr);
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

}
