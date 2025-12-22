package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.chain.ChainCommanderEditForm;
import com.vire.code.scenario.core.entity.vo.scenario.chain.ChainCommandListVO;
import com.vire.code.scenario.core.service.IChainCommandService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/chain")
@Validated
@Api(value = "指挥链-新", tags = "指挥链-新")
public class ChainCommandController {

    @Resource
    private IChainCommandService chainCommandService;

    @GetMapping
    @ApiOperation(value = "获取指挥链列表")
    public Result<List<ChainCommandListVO>> list(Long scenarioId) {
        return Result.success(chainCommandService.selectChainCommandByScenarioId(scenarioId));
    }

    @PutMapping
    @ApiOperation(value = "编辑指挥链")
    public void edit(@Valid ChainCommanderEditForm para) {
        chainCommandService.editChainCommand(para);
    }
}
