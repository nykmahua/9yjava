package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformGenerateScriptForm;
import com.vire.code.scenario.core.utils.scripts.GenerateScriptUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.IOException;

@RestController
@RequestMapping("/scenario-script")
@Validated
@Api(value = "脚本服务", tags = "脚本服务")
public class GenerateScriptController {

    @Resource
    private GenerateScriptUtils generateScriptUtils;

    @PostMapping
    @ApiOperation(value = "生成脚本并保存至minio")
    public Result<Void> generateScript(@Valid @RequestBody ScenarioPlatformGenerateScriptForm platformGenerateScriptForm) throws IOException {
        generateScriptUtils.generateScenarioScript(platformGenerateScriptForm.getScenarioId());
        return Result.success();
    }
}
