package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelGroupCreateRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelGroupModifyRequest;
import com.vire.code.scenario.module.service.INetworkProtocolModelGroupService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@Api(tags = "网络协议模型分组接口", value = "网络协议模型分组接口")
@RequestMapping("/network-protocol-model-group")
public class NetworkProtocolModelGroupController {

    @Resource
    private INetworkProtocolModelGroupService networkProtocolModelGroupService;

    @ApiOperation("新增网络协议模型分组接口")
    @PostMapping()
    public Result<Void> create(@RequestBody NetworkProtocolModelGroupCreateRequest request) {
        networkProtocolModelGroupService.create(request);
        return Result.success();
    }

    @ApiOperation("更新网络协议模型分组接口")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "网络协议模型分组接口ID", required = true) @PathVariable Long id,
            @RequestBody NetworkProtocolModelGroupModifyRequest request) {
        networkProtocolModelGroupService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除网络协议模型分组接口")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "网络协议模型分组接口ID", required = true) @PathVariable Long id) {
        networkProtocolModelGroupService.remove(id);
        return Result.success();
    }

}
