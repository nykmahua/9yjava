package com.vire.code.scenario.common.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.common.entity.form.ResourceLayerGroupCreateRequest;
import com.vire.code.scenario.common.entity.form.ResourceLayerGroupModifyRequest;
import com.vire.code.scenario.common.entity.vo.ResourceLayerTreeVo;
import com.vire.code.scenario.common.service.IResourceLayerGroupService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "资源图层分组接口", value = "资源图层分组接口")
@RequestMapping("/resource-layer-group")
public class ResourceLayerGroupController {

    @Resource
    private IResourceLayerGroupService resourceLayerGroupService;


    @ApiOperation("获取资源图层分组树接口")
    @GetMapping("/tree")
    public Result<List<ResourceLayerTreeVo>> getTree() {
        List<ResourceLayerTreeVo> tree = resourceLayerGroupService.getTree(null);
        return Result.success(tree);
    }

    @ApiOperation("新增资源图层分组接口")
    @PostMapping()
    public Result<Long> create(@RequestBody ResourceLayerGroupCreateRequest request) {
        long id = resourceLayerGroupService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新资源图层分组接口")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "资源图层分组接口ID", required = true) @PathVariable Long id,
            @RequestBody ResourceLayerGroupModifyRequest request) {
        resourceLayerGroupService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除资源图层分组接口")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "资源图层分组接口ID", required = true) @PathVariable Long id) {
        resourceLayerGroupService.remove(id);
        return Result.success();
    }

}
