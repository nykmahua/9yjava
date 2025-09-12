package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.PlatComponentCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatComponentModifyRequest;
import com.vire.code.scenario.module.entity.vo.PlatComponentVo;
import com.vire.code.scenario.module.service.IPlatComponentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-平台类型组件", value = "模型管理（新）-平台类型组件")
@RequestMapping("/platform-type-component")
public class PlatformTypeComponentController {

    @Resource
    private IPlatComponentService platComponentService;

    @ApiOperation("获取平台类型组件列表")
    @GetMapping
    public Result<List<PlatComponentVo>> getList(
            @ApiParam(name = "platTypeId", value = "平台类型ID") @RequestParam(value = "platTypeId") Long platTypeId,
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<PlatComponentVo> platComponents = platComponentService.getList(platTypeId, keyword);
        return Result.success(platComponents);
    }

    @ApiOperation("新增平台类型组件")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated PlatComponentCreateRequest request) {
        long id = platComponentService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新平台类型组件")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "平台类型组件ID", required = true) @PathVariable Long id,
            @RequestBody @Validated PlatComponentModifyRequest request) {
        platComponentService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除平台类型组件")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "平台类型组件ID", required = true) @PathVariable Long id) {
        platComponentService.remove(id);
        return Result.success();
    }

}
