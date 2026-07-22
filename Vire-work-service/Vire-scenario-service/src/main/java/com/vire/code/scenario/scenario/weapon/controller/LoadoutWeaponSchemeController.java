package com.vire.code.scenario.scenario.weapon.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutScheme;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutWeaponSchemeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 挂载方案控制器
 * 提供主武器管理和挂载方案管理的RESTful接口
 */
@Slf4j
@RestController
@RequestMapping("/loadoutScheme")
@Api(tags = "挂载方案")
public class LoadoutWeaponSchemeController {

    @Autowired
    private ILoadoutWeaponSchemeService loadoutWeaponSchemeService;

    /**
     * 创建挂载方案
     *
     * @param dto 创建挂载方案请求参数
     * @return 创建成功的挂载方案
     */
    @PostMapping("/create")
    @ApiOperation(value = "保存装配方案", notes = "保存装配方案")
    public Result createScheme(
            @Valid @RequestBody LoadoutScheme dto) {
        log.info("接收到创建挂载方案请求: {}", dto);
        loadoutWeaponSchemeService.createLoadoutScheme(dto);
        return Result.success();
    }

    /**
     * 更新挂载方案
     *
     * @param dto      更新信息
     * @return 更新后的挂载方案
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新挂载方案", notes = "更新挂载方案的基本信息和挂载配置")
    public Result updateScheme(
            @RequestBody LoadoutScheme dto) {
        loadoutWeaponSchemeService.updateLoadoutScheme(dto);
        return Result.success();
    }

    /**
     * 删除挂载方案
     *
     * @param schemeIds 方案ID
     * @return 操作结果
     */
    @GetMapping("/delete")
    @ApiOperation(value = "删除挂载方案", notes = "删除指定的挂载方案")
    public Result deleteScheme(
            @ApiParam(value = "方案ID", required = true)  String schemeIds) {
        log.info("接收到删除挂载方案请求: schemeId={}", schemeIds);
        loadoutWeaponSchemeService.deleteLoadoutScheme(schemeIds);
        return Result.success();
    }


    /**
     * 查询挂载方案
     *
     * @return 操作结果
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询挂载方案", notes = "查询指定的挂载方案")
    public Result<List<LoadoutScheme>> findScheme(@RequestBody LoadoutScheme dto) {
        return Result.success(loadoutWeaponSchemeService.findScheme(dto));
    }

}
