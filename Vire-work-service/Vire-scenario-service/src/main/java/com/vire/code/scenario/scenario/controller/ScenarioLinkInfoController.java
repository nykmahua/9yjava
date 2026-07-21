package com.vire.code.scenario.scenario.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.model.ScenarioLinkInfo;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkInfoSearchRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkInfoSaveRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkInfoEditRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioLinkInfoDeleteRequest;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkInfoVO;
import com.vire.code.scenario.scenario.entity.vo.ScenarioLinkInfoInfoVO;
import com.vire.code.scenario.scenario.service.IScenarioLinkInfoService;
import com.vire.code.utils.BaseUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.ArrayList;
import java.util.List;
import javax.validation.Valid;

/**
 * <p>
 * 想定-链路设置表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-20 15:18:48
 */
@RestController
@Api(tags = "想定-链路设置表服务", value = "想定-链路设置表服务")
@RequestMapping("/scenario-link-info")
@Validated
public class ScenarioLinkInfoController {

    @Resource
    private IScenarioLinkInfoService scenarioLinkInfoService;

    @GetMapping("/get-info-scenario")
    @ApiOperation(value = "获取当前想定下的链路设置数据")
    public Result<ScenarioLinkInfoVO> getInfoFromScenario(@ApiParam(value = "想定ID") @RequestParam(value = "scenarioId") Long scenarioId, @RequestParam String scenarioEditId) {
        ScenarioLinkInfoVO scenarioLinkInfo = scenarioLinkInfoService.getInfoFromScenario(scenarioId, scenarioEditId);
        return Result.success(scenarioLinkInfo);
    }

    @PutMapping
    @ApiOperation(value = "修改想定-链路设置表")
    public Result<?> update(@RequestParam String scenarioEditId, @Valid @RequestBody ScenarioLinkInfoEditRequest editRequest) {
        scenarioLinkInfoService.update(scenarioEditId, editRequest);
        return Result.success();
    }

}
