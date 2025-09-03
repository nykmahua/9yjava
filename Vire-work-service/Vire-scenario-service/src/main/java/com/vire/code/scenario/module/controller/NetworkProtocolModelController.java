package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelCreateRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelGetResponse;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelModifyRequest;
import com.vire.code.scenario.module.entity.form.NetworkProtocolModelTreeGetResponse;
import com.vire.code.scenario.module.service.INetworkProtocolModelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@Api(tags = "网络协议模型接口", value = "网络协议模型接口")
@RequestMapping("/network-protocol-model")
public class NetworkProtocolModelController {

    @Resource
    private INetworkProtocolModelService networkProtocolModelService;

    @ApiOperation("获取网络协议模型树")
    @GetMapping("/tree")
    public Result<NetworkProtocolModelTreeGetResponse> getNetworkProtocolModelTree(@RequestParam(required = false) String keyword) {
        NetworkProtocolModelTreeGetResponse tree = networkProtocolModelService.getTree(keyword);
        return Result.success(tree);
    }

    @ApiOperation("获取网络协议模型")
    @GetMapping("/{id}")
    public Result<NetworkProtocolModelGetResponse> getNetworkProtocolModel(
            @ApiParam(name = "id", value = "网络协议模型ID", required = true) @PathVariable Long id
    ) {
        NetworkProtocolModelGetResponse resp = networkProtocolModelService.getModel(id);
        return Result.success(resp);
    }

    @ApiOperation("新增网络协议模型")
    @PostMapping()
    public Result<Void> create(@RequestBody @Validated NetworkProtocolModelCreateRequest request) {
        networkProtocolModelService.create(request);
        return Result.success();
    }

    @ApiOperation("更新网络协议模型")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "网络协议模型ID", required = true) @PathVariable Long id,
            @RequestBody NetworkProtocolModelModifyRequest request) {
        networkProtocolModelService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除网络协议模型层")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "网络协议模型ID", required = true) @PathVariable Long id) {
        networkProtocolModelService.remove(id);
        return Result.success();
    }

}
