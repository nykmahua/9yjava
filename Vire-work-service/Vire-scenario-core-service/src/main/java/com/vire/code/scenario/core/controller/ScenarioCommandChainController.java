package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainEditForm;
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
    private IScenarioCommandChainService chainCommandService;

    @GetMapping
    @ApiOperation(value = "获取指挥链列表")
    public Result<List<ScenarioCommandChainListVO>> list(Long scenarioId) {
        return Result.success(chainCommandService.selectChainCommandByScenarioId(scenarioId));
    }

    @PutMapping
    @ApiOperation(value = "编辑指挥链")
    public void edit(@Valid @RequestBody ScenarioCommandChainEditForm para) {
        chainCommandService.editChainCommand(para);
    }
}
