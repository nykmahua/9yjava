package com.vire.code.scenario.common.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.common.entity.form.ResourceLayerCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceLayerModifyRequest;
import com.vire.code.scenario.common.entity.vo.ResourceLayerVo;
import com.vire.code.scenario.common.service.IResourceLayerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "资源图层接口", value = "资源图层接口")
@RequestMapping("/resource-layer")
public class ResourceLayerController {

    @Autowired
    private IResourceLayerService resourceLayerService;

    @ApiOperation("获取资源图层")
    @GetMapping("/{id}")
    public Result<ResourceLayerVo> get(
            @ApiParam(name = "id", value = "资源图层接口ID", required = true) @PathVariable Long id
    ) {
        ResourceLayerVo layer = resourceLayerService.get(id);
        return Result.success(layer);
    }

    @ApiOperation("新增资源图层接口")
    @PostMapping()
    public Result<Long> create(@RequestBody ResourceLayerCreateRequest request) {
        long id = resourceLayerService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新资源图层接口")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "资源图层接口ID", required = true) @PathVariable Long id,
            @RequestBody ResourceLayerModifyRequest request) {
        resourceLayerService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除资源图层接口")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "资源图层接口ID", required = true) @PathVariable Long id) {
        resourceLayerService.remove(id);
        return Result.success();
    }

}
