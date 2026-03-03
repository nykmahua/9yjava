package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformExternalLink;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSearchRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.external.ScenarioPlatformExternalLinkDeleteRequest;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkVO;
import com.vire.code.scenario.core.entity.vo.scenario.external.ScenarioPlatformExternalLinkInfoVO;
import com.vire.code.scenario.core.service.IScenarioPlatformExternalLinkService;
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
 * 想定平台外部链接服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 12:19:04
 */
@RestController
@Api(tags = "想定平台外部链接服务", value = "想定平台外部链接服务")
@RequestMapping("/scenario-platform-external-link")
@Validated
public class ScenarioPlatformExternalLinkController {

    @Resource
    private IScenarioPlatformExternalLinkService scenarioPlatformExternalLinkService;

    @GetMapping
    @ApiOperation(value = "获取想定平台外部链接列表")
    public Result<List<ScenarioPlatformExternalLinkVO>> list(ScenarioPlatformExternalLinkSearchRequest searchRequest) {
        List<ScenarioPlatformExternalLinkVO> scenarioPlatformExternalLinkList = scenarioPlatformExternalLinkService.list(searchRequest);
        return Result.success(scenarioPlatformExternalLinkList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取想定平台外部链接")
    public Result<ScenarioPlatformExternalLinkInfoVO> getInfo(@ApiParam(value = "平台ID") @RequestParam(value = "platformId") Long platformId) {
        ScenarioPlatformExternalLinkInfoVO scenarioPlatformExternalLink = scenarioPlatformExternalLinkService.getInfo(platformId);
        return Result.success(scenarioPlatformExternalLink);
    }

    @PostMapping
    @ApiOperation(value = "创建想定平台外部链接")
    public Result<?> create(@Valid @RequestBody ScenarioPlatformExternalLinkSaveRequest saveRequest) {
        scenarioPlatformExternalLinkService.create(saveRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除想定平台外部链接")
    public Result<?> delete(@ApiParam(value = "平台ID")@RequestParam(value = "platformId") Long platformId,@ApiParam(value = "想定ID")Long scenarioId) {
        scenarioPlatformExternalLinkService.delete(scenarioId,platformId);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除想定平台外部链接")
    public Result<?> deleteBatch(@Valid @RequestBody ScenarioPlatformExternalLinkDeleteRequest deleteRequest) {
        scenarioPlatformExternalLinkService.deleteBatch(deleteRequest);
        return Result.success();
    }

}
