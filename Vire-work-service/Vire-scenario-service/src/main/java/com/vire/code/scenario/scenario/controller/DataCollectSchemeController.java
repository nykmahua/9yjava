package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.DataCollectSchemeCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DataCollectSchemeModifyRequest;
import com.vire.code.scenario.scenario.entity.vo.DataCollectSchemeVo;
import com.vire.code.scenario.scenario.service.IDataCollectSchemeService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Api(tags = "数据采集方案", value = "数据采集方案")
@RequestMapping("/data-collect-scheme")
public class DataCollectSchemeController {

    @Resource
    private IDataCollectSchemeService dataCollectSchemeService;

    @ApiOperation("获取数据采集方案列表")
    @GetMapping
    @HasPermission(permission = PermissionConstants.DATA_COLLECT_SCHEME)
    public Result<List<DataCollectSchemeVo>> getList() {
        List<DataCollectSchemeVo> dataCollectSchemes = dataCollectSchemeService.getList();
        return Result.success(dataCollectSchemes);
    }

    @ApiOperation("获取数据采集方案")
    @GetMapping("/{id}")
    @HasPermission(permission = PermissionConstants.DATA_COLLECT_SCHEME_INFO)
    public Result<DataCollectSchemeVo> getById(
            @ApiParam(name = "id", value = "数据采集方案ID", required = true) @PathVariable Long id
    ) {
        DataCollectSchemeVo dataCollectScheme = dataCollectSchemeService.getById(id);
        return Result.success(dataCollectScheme);
    }

    @ApiOperation("新增数据采集方案")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated DataCollectSchemeCreateRequest request) {
        long id = dataCollectSchemeService.create(request);
        return Result.success(id);
    }

    @ApiOperation("更新数据采集方案")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "数据采集方案ID", required = true) @PathVariable Long id,
            @RequestBody @Validated DataCollectSchemeModifyRequest request) {
        dataCollectSchemeService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除数据采集方案")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "数据采集方案ID", required = true) @PathVariable Long id) {
        dataCollectSchemeService.remove(id);
        return Result.success();
    }

}
