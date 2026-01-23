package com.vire.code.scenario.core.controller;

import com.vire.code.base.entity.WSFScript;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformGenerateScriptForm;
import com.vire.code.scenario.core.service.IGenerateScriptService;
import com.vire.code.scenario.core.utils.scripts.GenerateScriptUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/scenario-script")
@Validated
@Api(value = "脚本服务", tags = "脚本服务")
public class GenerateScriptController {

    @Resource
    private IGenerateScriptService generateScriptService;

    @Resource
    private GenerateScriptUtils generateScriptUtils;

    @PostMapping
    @ApiOperation(value = "生成脚本并保存至minio")
    public Result<?> generateScript(@Valid @RequestBody ScenarioPlatformGenerateScriptForm platformGenerateScriptForm) throws IOException {
        generateScriptService.generateScenarioScript(platformGenerateScriptForm.getScenarioId());
        return Result.success();
    }

    @GetMapping
    @ApiOperation(value = "预览脚本")
    public Result<List<WSFScript>> previewScript(@Valid ScenarioPlatformGenerateScriptForm platformGenerateScriptForm) throws IOException {
        return Result.success(generateScriptService.previewScript(platformGenerateScriptForm.getScenarioId()));
    }
}
