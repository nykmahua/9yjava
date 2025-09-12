package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.PlatParamCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatParamModifyRequest;
import com.vire.code.scenario.module.entity.vo.PlatParamVo;
import com.vire.code.scenario.module.service.IPlatParamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-平台类型参数", value = "模型管理（新）-平台类型参数")
@RequestMapping("/platform-type-param")
public class PlatformTypeParamController {

    @Resource
    private IPlatParamService platParamService;

    @ApiOperation("获取平台类型参数列表")
    @GetMapping
    public Result<List<PlatParamVo>> getList(
            @ApiParam(name = "platTypeId", value = "模型ID") @RequestParam(value = "platTypeId") Long platTypeId,
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<PlatParamVo> platParams = platParamService.getList(platTypeId, keyword);
        return Result.success(platParams);
    }

    @ApiOperation("新增平台类型参数")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated PlatParamCreateRequest request) {
        long id = platParamService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新平台类型参数")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "平台类型参数ID", required = true) @PathVariable Long id,
            @RequestBody @Validated PlatParamModifyRequest request) {
        platParamService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除平台类型参数")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "平台类型参数ID", required = true) @PathVariable Long id) {
        platParamService.remove(id);
        return Result.success();
    }

}
