package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.scenario.group.ScenarioGroupAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.group.ScenarioGroupEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.group.ScenarioGroupSearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.group.ScenarioGroupVO;
import com.vire.code.scenario.core.service.IScenarioGroupService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 想定组服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-09 11:49:15
 */
@RestController
@Api(tags = "想定组服务", value = "想定组服务")
@RequestMapping("/scenario-group")
public class ScenarioGroupController {

    @Resource
    private IScenarioGroupService scenarioGroupService;

    @GetMapping
    @ApiOperation(value = "想定组列表")
    public Result<List<ScenarioGroupVO>> list(@Valid ScenarioGroupSearchForm scenarioGroupSearchForm) {
        return Result.success(scenarioGroupService.selectList(scenarioGroupSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "新增想定组")
    public Result<Void> create(@Valid @RequestBody ScenarioGroupAddForm scenarioGroupAddForm) {
        scenarioGroupService.create(scenarioGroupAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改想定组")
    public Result<Void> update(@Valid @RequestBody ScenarioGroupEditForm scenarioGroupEditForm) {
        scenarioGroupService.update(scenarioGroupEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除想定组")
    public Result<Void> delete(@RequestParam(value = "id") Long id) {
        scenarioGroupService.delete(id);
        return Result.success();
    }

}
