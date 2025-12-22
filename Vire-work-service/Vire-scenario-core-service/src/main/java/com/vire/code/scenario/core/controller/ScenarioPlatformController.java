package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.platform.EditPlatformParamForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.PlatformSearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.platform.PlatformVO;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/platform")
@Validated
@Api(value = "想定平台-新", tags = "想定平台-新")
public class ScenarioPlatformController {

    @Resource
    private IScenarioPlatformService scenarioPlatformService;

    @GetMapping
    @ApiOperation(value = "获取平台列表")
    public Result<List<PlatformVO>> list(PlatformSearchForm platformSearchForm) {
        return Result.success(scenarioPlatformService.selectScenarioPlatformVOList(platformSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存平台")
    public Result<Void> save(PlatformAddForm platformAddForm) {
        scenarioPlatformService.saveScenarioPlatform(platformAddForm);
        return Result.success();
    }

    @PutMapping("/edit-platform-params")
    @ApiOperation(value = "编辑平台")
    public Result<Void> editPlatformParams(EditPlatformParamForm editPlatformParamForm) throws Exception {
        scenarioPlatformService.editPlatformParams(editPlatformParamForm);
        return Result.success();
    }




}
