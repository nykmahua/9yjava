package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.PlatTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatTypeModifyRequest;
import com.vire.code.scenario.module.entity.vo.PlatTypeVo;
import com.vire.code.scenario.module.service.IPlatTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-平台类型", value = "模型管理（新）-平台类型")
@RequestMapping("/platform-type")
public class PlatformTypeController {

    @Resource
    private IPlatTypeService platTypeService;

    @ApiOperation("获取平台类型列表")
    @GetMapping
    public Result<List<PlatTypeVo>> getList(
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword,
            @ApiParam(name = "categoryLevel1", value = "一级分类") @RequestParam(value = "categoryLevel1", required = false) String categoryLevel1,
            @ApiParam(name = "categoryLevel2", value = "二级分类") @RequestParam(value = "categoryLevel2", required = false) String categoryLevel2
    ) {
        List<PlatTypeVo> platTypes = platTypeService.getList(categoryLevel1, categoryLevel2, keyword);
        return Result.success(platTypes);
    }

    @ApiOperation("新增平台类型")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated PlatTypeCreateRequest request) {
        long id = platTypeService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新平台类型")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "平台类型ID", required = true) @PathVariable Long id,
            @RequestBody @Validated PlatTypeModifyRequest request) {
        platTypeService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除平台类型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "平台类型ID", required = true) @PathVariable Long id) {
        platTypeService.remove(id);
        return Result.success();
    }

}
