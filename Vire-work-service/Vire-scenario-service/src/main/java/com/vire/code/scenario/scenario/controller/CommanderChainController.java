package com.vire.code.scenario.scenario.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.ModifyCommanderChainPara;
import com.vire.code.scenario.scenario.service.ICommanderChainService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/1 17:36
 */
@RestController
@Api(tags = "指挥链", value = "指挥链")
@RequestMapping("/commander-chain")
public class CommanderChainController {

    @Autowired
    private ICommanderChainService commanderChainService;


    @ApiOperation(value = "查询指挥链")
    @GetMapping("/getByScenarioId")
    public Result<List<JsonNode>> getByScenarioId(@RequestParam String scenarioEditId) {
        List<JsonNode> chains = commanderChainService.getCommanderChainByScenarioId(scenarioEditId);
        return Result.success(chains);
    }

    @ApiOperation(value = "修改指挥链")
    @PostMapping("/modify")
    public Result<String> modify(@Validated @RequestBody ModifyCommanderChainPara para) {
        commanderChainService.modifyCommanderChain(para);
        return Result.success("修改成功");
    }

}
