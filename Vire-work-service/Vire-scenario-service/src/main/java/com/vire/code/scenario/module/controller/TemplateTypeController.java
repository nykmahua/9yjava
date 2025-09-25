package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.TemplateTypeCreateRequest;
import com.vire.code.scenario.module.entity.form.TemplateTypeModifyRequest;
import com.vire.code.scenario.module.entity.vo.TemplateTypeVo;
import com.vire.code.scenario.module.service.ITemplateTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-模板类型", value = "模型管理（新）-模板类型")
@RequestMapping("/template-type")
public class TemplateTypeController {

    @Resource
    private ITemplateTypeService templateTypeService;


    @ApiOperation("获取模板类型列表")
    @GetMapping
    public Result<List<TemplateTypeVo>> getList(
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<TemplateTypeVo> templateTypes = templateTypeService.getList(keyword);
        return Result.success(templateTypes);
    }

    @ApiOperation("新增模板类型")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated TemplateTypeCreateRequest request) {
        long id = templateTypeService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新模板类型")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "模板类型ID", required = true) @PathVariable Long id,
            @RequestBody @Validated TemplateTypeModifyRequest request) {
        templateTypeService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除模板类型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "模板类型ID", required = true) @PathVariable Long id) {
        templateTypeService.remove(id);
        return Result.success();
    }

}
