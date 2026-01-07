package com.vire.code.scenario.core.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamSearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformParamVO;
import com.vire.code.scenario.core.service.IScenarioPlatformParamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 平台参数表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-06 10:25:08
 */
@RestController
@Api(tags = "平台参数表服务", value = "平台参数表服务")
@RequestMapping("/scenario-platform-param")
public class ScenarioPlatformParamController {

    @Resource
    private IScenarioPlatformParamService scenarioPlatformParamService;

    @GetMapping
    @ApiOperation(value = "平台参数列表")
    public Result<List<ScenarioPlatformParamVO>> list(ScenarioPlatformParamSearchForm scenarioPlatformParamSearchForm) {
        return Result.success(scenarioPlatformParamService.selectList(scenarioPlatformParamSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存平台参数")
    public Result<Void> create(@Valid @RequestBody ScenarioPlatformParamAddForm scenarioPlatformParamAddForm) {
        scenarioPlatformParamService.create(scenarioPlatformParamAddForm);
        return Result.success();
    }
}
