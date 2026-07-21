package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.model.ScenarioLinkRule;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleSearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleSaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkRuleDeleteRequest;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkRuleVO;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkRuleInfoVO;
import com.vire.code.scenario.scenario.service.IScenarioLinkRuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import javax.validation.Valid;

/**
 * <p>
 * 链路规则表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-20 19:50:38
 */
@RestController
@Api(tags = "链路规则表服务", value = "链路规则表服务")
@RequestMapping("/scenario-link-rule")
@Validated
public class ScenarioLinkRuleController {

    @Resource
    private IScenarioLinkRuleService scenarioLinkRuleService;

    @GetMapping("/page")
    @ApiOperation(value = "获取链路规则表列表-分页")
    public Result<Page<ScenarioLinkRuleVO>> selectPage(Page<ScenarioLinkRule> page,ScenarioLinkRuleSearchRequest searchRequest) {
        return Result.success(scenarioLinkRuleService.selectPage(page,searchRequest));
    }

    @GetMapping
    @ApiOperation(value = "获取链路规则表列表")
    public Result<List<ScenarioLinkRuleVO>> list(ScenarioLinkRuleSearchRequest searchRequest) {
        List<ScenarioLinkRuleVO> scenarioLinkRuleList = scenarioLinkRuleService.list(searchRequest);
        return Result.success(scenarioLinkRuleList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取单条链路规则")
    public Result<ScenarioLinkRuleInfoVO> getInfo(@ApiParam(value = "链路规则表ID") @RequestParam(value = "id") Long id) {
        ScenarioLinkRuleInfoVO scenarioLinkRule = scenarioLinkRuleService.getInfo(id);
        return Result.success(scenarioLinkRule);
    }

    @PostMapping
    @ApiOperation(value = "创建链路规则表")
    public Result<Long> create(@Valid @RequestBody ScenarioLinkRuleSaveRequest saveRequest) {
        return Result.success( scenarioLinkRuleService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改链路规则表")
    public Result<?> update(@Valid @RequestBody ScenarioLinkRuleEditRequest editRequest) {
        scenarioLinkRuleService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除链路规则表")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        scenarioLinkRuleService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除链路规则表")
    public Result<?> deleteBatch(@Valid @RequestBody ScenarioLinkRuleDeleteRequest deleteRequest) {
        scenarioLinkRuleService.deleteBatch(deleteRequest);
        return Result.success();
    }

}
