package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainAddForm;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformDeleteForm;
import com.vire.code.scenario.core.entity.vo.scenario.chain.ScenarioCommandChainListVO;
import com.vire.code.scenario.core.service.IScenarioCommandChainService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/scenario-command-chain")
@Validated
@Api(value = "指挥链-新", tags = "指挥链-新")
public class ScenarioCommandChainController {

    @Resource
    private IScenarioCommandChainService scenarioCommandChainService;

    @GetMapping
    @ApiOperation(value = "获取指挥链列表")
    public Result<List<ScenarioCommandChainListVO>> list(Long scenarioId) {
        return Result.success(scenarioCommandChainService.selectChainCommandByScenarioId(scenarioId));
    }

    @PostMapping
    @ApiOperation(value = "保存指挥链")
    public Result<Void> save(@Valid @RequestBody ScenarioCommandChainAddForm scenarioCommandChainAddForm) {
        scenarioCommandChainService.save(scenarioCommandChainAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "编辑指挥链")
    public Result<Void> edit(@Valid @RequestBody ScenarioCommandChainEditForm para) {
        scenarioCommandChainService.editChainCommand(para);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除指挥链")
    public Result<Void> delete(@Valid @RequestBody ScenarioCommandChainDeleteForm scenarioCommandChainDeleteForm) {
        scenarioCommandChainService.delete(scenarioCommandChainDeleteForm);
        return Result.success();
    }
}
