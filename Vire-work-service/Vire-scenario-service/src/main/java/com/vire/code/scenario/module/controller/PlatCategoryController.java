package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.PlatCategoryCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatCategoryModifyRequest;
import com.vire.code.scenario.module.entity.vo.PlatCategoryTreeVo;
import com.vire.code.scenario.module.service.IPlatCategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Api(tags = "模型管理（新）-平台类型分类", value = "模型管理（新）-平台类型分类")
@RequestMapping("/plat-category")
public class PlatCategoryController {

    private final IPlatCategoryService platCategoryService;

    public PlatCategoryController(IPlatCategoryService platCategoryService) {
        this.platCategoryService = platCategoryService;
    }

    @ApiOperation("获取平台类型分类树")
    @GetMapping
    public Result<List<PlatCategoryTreeVo>> getTree() {
        List<PlatCategoryTreeVo> tree = platCategoryService.getTree();
        return Result.success(tree);
    }

    @ApiOperation("新增平台类型分类")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated PlatCategoryCreateRequest request) {
        long id = platCategoryService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新平台类型分类")
    @PutMapping("/{id}")
    public Result<?> modify(
            @ApiParam(name = "id", value = "平台类型分类ID", required = true) @PathVariable Long id,
            @RequestBody @Validated PlatCategoryModifyRequest request) {
        platCategoryService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除平台类型分类")
    @DeleteMapping("/{id}")
    public Result<?> delete(
            @ApiParam(name = "id", value = "平台类型分类ID", required = true) @PathVariable Long id) {
        platCategoryService.remove(id);
        return Result.success();
    }

}
