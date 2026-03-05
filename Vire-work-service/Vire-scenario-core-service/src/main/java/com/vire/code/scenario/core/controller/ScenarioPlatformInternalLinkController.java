package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.form.scenario.internal.ScenarioPlatformInternalLinkSaveRequest;
import com.vire.code.scenario.core.entity.vo.scenario.internal.ScenarioPlatformInternalLinkInfoVO;
import com.vire.code.scenario.core.service.IScenarioPlatformInternalLinkService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 想定平台内部总线表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 18:08:33
 */
@RestController
@Api(tags = "想定平台内部总线表服务", value = "想定平台内部总线表服务")
@RequestMapping("/scenario-platform-internal-link")
@Validated
public class ScenarioPlatformInternalLinkController {

    @Resource
    private IScenarioPlatformInternalLinkService scenarioPlatformInternalLinkService;

    @GetMapping("/get-info")
    @ApiOperation(value = "获取想定平台内部总线表")
    public Result<List<ScenarioPlatformInternalLinkInfoVO>> getInfo(@ApiParam(value = "平台ID") @RequestParam(value = "platformId") Long platformId,@ApiParam(value = "想定ID")@RequestParam(value = "scenarioId") Long scenarioId) {
        List<ScenarioPlatformInternalLinkInfoVO> scenarioPlatformInternalLink = scenarioPlatformInternalLinkService.getInfo(platformId,scenarioId);
        return Result.success(scenarioPlatformInternalLink);
    }

    @PostMapping
    @ApiOperation(value = "创建想定平台内部总线表")
    public Result<?> create(@Valid @RequestBody ScenarioPlatformInternalLinkSaveRequest saveRequest) {
        scenarioPlatformInternalLinkService.create(saveRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除想定平台内部总线表")
    public Result<?> delete(@RequestParam(value = "platformId") Long platformId,@RequestParam(value = "scenarioId") Long scenarioId) {
        scenarioPlatformInternalLinkService.delete(platformId,scenarioId);
        return Result.success();
    }
}
