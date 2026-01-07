package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.force.*;
import com.vire.code.scenario.core.entity.vo.scenario.force.ScenarioForceCompositionVO;
import com.vire.code.scenario.core.service.IScenarioForceCompositionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 * 想定兵力编成表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-05 09:57:32
 */
@RestController
@Api(tags = "想定兵力编成表服务", value = "想定兵力编成表服务")
@RequestMapping("/scenario-force-composition")
@Validated
public class ScenarioForceCompositionController {

    @Resource
    private IScenarioForceCompositionService scenarioForceCompositionService;

    @GetMapping
    @ApiOperation(value = "获取兵力编成列表")
    public Result<List<ScenarioForceCompositionVO>> list(@Valid ScenarioForceCompositionSearchForm scenarioForceCompositionSearchForm) {
        return Result.success(scenarioForceCompositionService.selectList(scenarioForceCompositionSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "新增兵力编成")
    public Result<Void> create(@Valid @RequestBody ScenarioForceCompositionAddForm scenarioForceCompositionAddForm) {
        scenarioForceCompositionService.create(scenarioForceCompositionAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改兵力编成")
    public Result<Void> update(@Valid @RequestBody ScenarioForceCompositionEditForm scenarioForceCompositionEditForm) {
        scenarioForceCompositionService.update(scenarioForceCompositionEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除兵力编成")
    public Result<Void> delete(@Valid @RequestBody ScenarioForceCompositionDeleteForm scenarioForceCompositionDeleteForm) {
        scenarioForceCompositionService.delete(scenarioForceCompositionDeleteForm);
        return Result.success();
    }

    @PostMapping("/copy")
    @ApiOperation(value = "复制")
    public Result<Void> copy(@Valid @RequestBody ScenarioForceCompositionCopyForm scenarioForceCompositionCopyForm) {
        scenarioForceCompositionService.copy(scenarioForceCompositionCopyForm);
        return Result.success();
    }

    @PostMapping("/export-excel")
    @ApiOperation(value = "导出excel")
    public void exportExcel(@RequestBody ScenarioForceCompositionCopyForm scenarioForceCompositionCopyForm, HttpServletResponse response) throws IOException {
        scenarioForceCompositionService.exportExcel(scenarioForceCompositionCopyForm,response);
    }

}
