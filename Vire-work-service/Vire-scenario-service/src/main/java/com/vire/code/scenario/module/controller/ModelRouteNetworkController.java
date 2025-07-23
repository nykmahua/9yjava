package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.ModelRouteNetworkCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelRouteNetworkModifyRequest;
import com.vire.code.scenario.module.entity.vo.ModelRouteNetworkVo;
import com.vire.code.scenario.module.service.IModelRouteNetworkService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 路网数据 前端控制器
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-07-22 09:43:41
 */
@RestController
@Api(tags = "路网数据管理接口", value = "路网数据管理接口")
@RequestMapping("/model-route-network")
public class ModelRouteNetworkController {

    @Resource
    private IModelRouteNetworkService modelRouteNetworkService;

    @ApiOperation("获取所有路网数据")
    @GetMapping
    public Result<List<ModelRouteNetworkVo>> getAll(
            @ApiParam(name = "s", value = "搜索字段", required = false) @RequestParam(value = "s", required = false) String searchString) {
        List<ModelRouteNetworkVo> routeNetworks = modelRouteNetworkService.getAll(searchString);
        return Result.success(routeNetworks);
    }

    @ApiOperation("新增路网数据")
    @PostMapping()
    public Result<Void> create(@RequestBody ModelRouteNetworkCreateRequest request) {
        modelRouteNetworkService.create(request);
        return Result.success();
    }

    @ApiOperation("更新路网数据")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "路网数据ID", required = true) @PathVariable Long id,
            @RequestBody ModelRouteNetworkModifyRequest request) {
        modelRouteNetworkService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除路网数据")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "路网数据ID", required = true) @PathVariable Long id) {
        modelRouteNetworkService.remove(id);
        return Result.success();
    }

}
