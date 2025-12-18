package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.ScenarioPlatformComponentCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioPlatformComponentModifyRequest;
import com.vire.code.scenario.scenario.entity.vo.ScenarioPlatformComponentVo;
import com.vire.code.scenario.scenario.service.IScenarioPlatformComponentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 想定平台组件服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-18 10:37:25
 */
@RestController
@Api(tags = "想定平台组件服务", value = "想定平台组件服务")
@RequestMapping("/scenario-platform-component")
public class ScenarioPlatformComponentController {

    @Autowired
    private IScenarioPlatformComponentService scenarioPlatformComponentService;

    @GetMapping("")
    @ApiOperation(value = "获取想定平台组件列表", notes = "获取想定平台组件列表")
    public Result<List<ScenarioPlatformComponentVo>> getList() {
        List<ScenarioPlatformComponentVo> scenarioPlatformComponentList = scenarioPlatformComponentService.getList();
        return Result.success(scenarioPlatformComponentList);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取想定平台组件", notes = "根据想定ID获取想定平台组件")
    public Result<ScenarioPlatformComponentVo> getById(@ApiParam(value = "想定平台组件ID") @PathVariable long id) {
        ScenarioPlatformComponentVo scenarioPlatformComponent = scenarioPlatformComponentService.getById(id);
        return Result.success(scenarioPlatformComponent);
    }

    @PostMapping("")
    @ApiOperation(value = "创建想定平台组件")
    public Result<Long> create(@Validated @RequestBody ScenarioPlatformComponentCreateRequest request) {
        Long id = scenarioPlatformComponentService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改想定平台组件")
    public Result<?> modify(@ApiParam(value = "想定平台组件ID") @PathVariable long id,
                            @Validated @RequestBody ScenarioPlatformComponentModifyRequest request) {
        scenarioPlatformComponentService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除想定平台组件")
    public Result<?> remove(@ApiParam(value = "想定平台组件ID") @PathVariable long id) {
        scenarioPlatformComponentService.remove(id);
        return Result.success();
    }

}
