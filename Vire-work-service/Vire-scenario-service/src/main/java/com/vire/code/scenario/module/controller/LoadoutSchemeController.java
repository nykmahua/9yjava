package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeCreateRequest;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeModifyRequest;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeSwitchRequest;
import com.vire.code.scenario.module.entity.vo.LoadoutSchemeVo;
import com.vire.code.scenario.module.service.ILoadoutSchemeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 挂载方案服务
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-12-10 14:18:37
 */
@RestController
@Api(tags = "挂载方案服务", value = "挂载方案服务")
@RequestMapping("/loadout-scheme")
public class LoadoutSchemeController {

    @Autowired
    private ILoadoutSchemeService loadoutSchemeService;

    @GetMapping("")
    @ApiOperation(value = "获取挂载方案列表", notes = "获取挂载方案列表")
    public Result<List<LoadoutSchemeVo>> getList(
            @ApiParam(value = "模型库ID") @RequestParam() long libraryId,
            @ApiParam(value = "平台类型") @RequestParam() long platformTypeId) {
        List<LoadoutSchemeVo> loadoutSchemeList = loadoutSchemeService.getList(libraryId, platformTypeId);
        return Result.success(loadoutSchemeList);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取挂载方案", notes = "根据想定ID获取挂载方案")
    public Result<LoadoutSchemeVo> getById(@ApiParam(value = "挂载方案ID") @PathVariable long id) {
        LoadoutSchemeVo loadoutScheme = loadoutSchemeService.getById(id);
        return Result.success(loadoutScheme);
    }

    @PostMapping("")
    @ApiOperation(value = "创建挂载方案")
    public Result<Long> create(@Validated @RequestBody LoadoutSchemeCreateRequest request) {
        Long id = loadoutSchemeService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改挂载方案")
    public Result<?> modify(@ApiParam(value = "挂载方案ID") @PathVariable long id,
                            @Validated @RequestBody LoadoutSchemeModifyRequest request) {
        loadoutSchemeService.modify(id, request);
        return Result.success();
    }

    @PostMapping("/switch-scheme")
    @ApiOperation(value = "切换挂载方案")
    public Result<?> switchScheme(@Validated @RequestBody LoadoutSchemeSwitchRequest request) {
        loadoutSchemeService.switchScheme(request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除挂载方案")
    public Result<?> remove(@ApiParam(value = "挂载方案ID") @PathVariable long id) {
        loadoutSchemeService.remove(id);
        return Result.success();
    }

}
