package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.service.INetworkProtocolService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@Api(tags = "网络协议接口", value = "网络协议接口")
@RequestMapping("/network-protocol")
public class NetworkProtocolController {

    @Resource
    private INetworkProtocolService networkProtocolService;

    @ApiOperation("获取网络协议树")
    @GetMapping("/tree")
    public Result<NetworkProtocolTreeGetResponse> getNetworkProtocolTree(@RequestParam(required = false) String keyword) {
        NetworkProtocolTreeGetResponse tree = networkProtocolService.getTree(keyword);
        return Result.success(tree);
    }

    @ApiOperation("新增网络协议")
    @PostMapping()
    public Result<Void> create(@RequestBody NetworkProtocolCreateRequest request) {
        networkProtocolService.create(request);
        return Result.success();
    }

    @ApiOperation("更新网络协议")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "网络协议ID", required = true) @PathVariable Long id,
            @RequestBody NetworkProtocolModifyRequest request) {
        networkProtocolService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除网络协议层")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "网络协议ID", required = true) @PathVariable Long id) {
        networkProtocolService.remove(id);
        return Result.success();
    }

}
