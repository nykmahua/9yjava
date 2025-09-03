package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.NetworkProtocolLayerCreateRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolLayerModifyRequest;
import com.vire.code.scenario.module.service.INetworkProtocolLayerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@Api(tags = "网络协议层接口", value = "网络协议层接口")
@RequestMapping("/network-protocol-layer")
public class NetworkProtocolLayerController {

    @Resource
    private INetworkProtocolLayerService networkProtocolLayerService;

    @ApiOperation("新增网络协议层")
    @PostMapping()
    public Result<Void> create(@RequestBody NetworkProtocolLayerCreateRequest request) {
        networkProtocolLayerService.create(request);
        return Result.success();
    }

    @ApiOperation("更新网络协议层")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "网络协议层ID", required = true) @PathVariable Long id,
            @RequestBody NetworkProtocolLayerModifyRequest request) {
        networkProtocolLayerService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除网络协议层")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "网络协议层ID", required = true) @PathVariable Long id) {
        networkProtocolLayerService.remove(id);
        return Result.success();
    }

}
