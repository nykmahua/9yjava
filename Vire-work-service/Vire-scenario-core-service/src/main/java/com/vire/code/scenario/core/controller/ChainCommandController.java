package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.chain.ChainCommanderEditForm;
import com.vire.code.scenario.core.entity.vo.scenario.chain.ChainCommandListVO;
import com.vire.code.scenario.core.service.IChainCommandService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/chain")
@Validated
public class ChainCommandController {

    @Resource
    private IChainCommandService chainCommandService;

    @GetMapping
    public Result<List<ChainCommandListVO>> list(Long scenarioId) {
        return Result.success(chainCommandService.selectChainCommandByScenarioId(scenarioId));
    }

    @PutMapping
    public void edit(ChainCommanderEditForm para) {
        chainCommandService.editChainCommand(para);
    }
}
