package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.ModelParamCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelParamModifyRequest;
import com.vire.code.scenario.module.entity.vo.ModelParamVo;
import com.vire.code.scenario.module.service.IModelParamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-模型参数", value = "模型管理（新）-模型参数")
@RequestMapping("/model-param")
public class ModelParamController {

    @Resource
    private IModelParamService modelParamService;

    @ApiOperation("获取模型参数列表")
    @GetMapping
    public Result<List<ModelParamVo>> getList(
            @ApiParam(name = "modelId", value = "模型ID") @RequestParam(value = "modelId") Long modelId,
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<ModelParamVo> modelParams = modelParamService.getList(modelId, keyword);
        return Result.success(modelParams);
    }

    @ApiOperation("新增模型参数")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated ModelParamCreateRequest request) {
        long id = modelParamService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新模型参数")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "模型参数ID", required = true) @PathVariable Long id,
            @RequestBody @Validated ModelParamModifyRequest request) {
        modelParamService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除模型参数")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "模型参数ID", required = true) @PathVariable Long id) {
        modelParamService.remove(id);
        return Result.success();
    }

}
