package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.UnitTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.UnitTypeModifyRequest;
import com.vire.code.scenario.module.entity.vo.UnitTypeVo;
import com.vire.code.scenario.module.service.IUnitTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-单位类型", value = "模型管理（新）-单位类型")
@RequestMapping("/unit-type")
public class UnitTypeController {

    @Resource
    private IUnitTypeService unitTypeService;

    @ApiOperation("获取单位类型列表")
    @GetMapping
    public Result<List<UnitTypeVo>> getList(
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<UnitTypeVo> unitTypes = unitTypeService.getList(keyword);
        return Result.success(unitTypes);
    }

    @ApiOperation("新增单位类型")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated UnitTypeCreateRequest request) {
        long id = unitTypeService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新单位类型")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "单位类型ID", required = true) @PathVariable Long id,
            @RequestBody @Validated UnitTypeModifyRequest request) {
        unitTypeService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除单位类型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "单位类型ID", required = true) @PathVariable Long id) {
        unitTypeService.remove(id);
        return Result.success();
    }

}
