package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.PlatComponentParamCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatComponentParamModifyRequest;
import com.vire.code.scenario.module.entity.vo.PlatComponentParamVo;
import com.vire.code.scenario.module.service.IPlatComponentParamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-平台类型组件参数", value = "模型管理（新）-平台类型组件参数")
@RequestMapping("/platform-type-component-param")
public class PlatformTypeComponentParamController {

    @Resource
    private IPlatComponentParamService platComponentParamService;

    @ApiOperation("获取平台类型组件参数列表")
    @GetMapping
    public Result<List<PlatComponentParamVo>> getList(
            @ApiParam(name = "componentId", value = "组件ID") @RequestParam(value = "componentId") Long componentId,
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<PlatComponentParamVo> platComponentParams = platComponentParamService.getList(componentId, keyword);
        return Result.success(platComponentParams);
    }

    @ApiOperation("新增平台类型组件参数")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated PlatComponentParamCreateRequest request) {
        long id = platComponentParamService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新平台类型组件参数")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "平台类型组件参数ID", required = true) @PathVariable Long id,
            @RequestBody @Validated PlatComponentParamModifyRequest request) {
        platComponentParamService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除平台类型组件参数")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "平台类型组件参数ID", required = true) @PathVariable Long id) {
        platComponentParamService.remove(id);
        return Result.success();
    }

}
