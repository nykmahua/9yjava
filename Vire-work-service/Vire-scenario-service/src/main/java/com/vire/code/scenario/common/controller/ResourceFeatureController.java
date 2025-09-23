package com.vire.code.scenario.common.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.common.entity.form.ResourceFeatureCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceFeatureModifyRequest;
import com.vire.code.scenario.common.service.IResourceFeatureService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(tags = "资源要素接口", value = "资源要素接口")
@RequestMapping("/resource-feature")
public class ResourceFeatureController {

    @Autowired
    private IResourceFeatureService resourceFeatureService;

    @ApiOperation("新增资源要素接口")
    @PostMapping()
    public Result<Long> create(@RequestBody ResourceFeatureCreateRequest request) {
        long id = resourceFeatureService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新资源要素接口")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "资源要素接口ID", required = true) @PathVariable Long id,
            @RequestBody ResourceFeatureModifyRequest request) {
        resourceFeatureService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除资源要素接口")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "资源要素接口ID", required = true) @PathVariable Long id) {
        resourceFeatureService.remove(id);
        return Result.success();
    }

}
