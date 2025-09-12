package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.ModelTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelTypeModifyRequest;
import com.vire.code.scenario.module.entity.vo.ModelTypeTreeVo;
import com.vire.code.scenario.module.entity.vo.ModelTypeVo;
import com.vire.code.scenario.module.service.IModelTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-模型类型", value = "模型管理（新）-模型类型")
@RequestMapping("/model-type")
public class ModelTypeController {

    @Resource
    private IModelTypeService modelTypeService;

    @ApiOperation("获取模型类型树")
    @GetMapping("/tree")
    public Result<List<ModelTypeTreeVo>> getTree(
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<ModelTypeTreeVo> modelTypes = modelTypeService.getTree(keyword);
        return Result.success(modelTypes);
    }

    @ApiOperation("获取模型类型列表")
    @GetMapping
    public Result<List<ModelTypeVo>> getList(
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<ModelTypeVo> modelTypes = modelTypeService.getList(keyword);
        return Result.success(modelTypes);
    }

    @ApiOperation("新增模型类型")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated ModelTypeCreateRequest request) {
        long id = modelTypeService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新模型类型")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "模型类型ID", required = true) @PathVariable Long id,
            @RequestBody @Validated ModelTypeModifyRequest request) {
        modelTypeService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除模型类型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "模型类型ID", required = true) @PathVariable Long id) {
        modelTypeService.remove(id);
        return Result.success();
    }

}
