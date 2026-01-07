package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentParamAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentParamSearchForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamAddForm;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentParamService;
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
@RequestMapping("/scenario-platform-component-param")
public class ScenarioPlatformComponentParamController {

    @Resource
    private IScenarioPlatformComponentParamService scenarioPlatformComponentParamService;

    @GetMapping
    @ApiOperation(value = "平台组件参数列表")
    public Result<List<ScenarioPlatformComponentParamVO>> list(ScenarioPlatformComponentParamSearchForm scenarioPlatformComponentSearchForm) {
        return Result.success(scenarioPlatformComponentParamService.selectList(scenarioPlatformComponentSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存平台组件参数")
    public Result<Void> create(@Valid @RequestBody ScenarioPlatformComponentParamAddForm scenarioPlatformComponentParamAddForm) {
        scenarioPlatformComponentParamService.create(scenarioPlatformComponentParamAddForm);
        return Result.success();
    }
}
