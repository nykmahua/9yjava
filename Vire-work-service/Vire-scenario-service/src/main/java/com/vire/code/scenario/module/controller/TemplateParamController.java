package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.TemplateParamCreateRequest;
import com.vire.code.scenario.module.entity.form.TemplateParamModifyRequest;
import com.vire.code.scenario.module.entity.vo.TemplateParamVo;
import com.vire.code.scenario.module.service.ITemplateParamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-模板参数", value = "模型管理（新）-模板参数")
@RequestMapping("/template-param")
public class TemplateParamController {

    @Resource
    private ITemplateParamService templateParamService;


    @ApiOperation("获取模板参数列表")
    @GetMapping
    public Result<List<TemplateParamVo>> getList(
            @ApiParam(value = "模板类型ID") @RequestParam(required = false) Long typeId,
            @ApiParam(value = "模板类型名称") @RequestParam(required = false) String typeName) {
        List<TemplateParamVo> templateParams = templateParamService.getList(typeId, typeName);
        return Result.success(templateParams);
    }

    @ApiOperation("新增模板参数")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated TemplateParamCreateRequest request) {
        long id = templateParamService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新模板参数")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "模板参数ID", required = true) @PathVariable Long id,
            @RequestBody @Validated TemplateParamModifyRequest request) {
        templateParamService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除模板参数")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "模板参数ID", required = true) @PathVariable Long id) {
        templateParamService.remove(id);
        return Result.success();
    }

}
