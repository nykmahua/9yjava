package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.RouteEditForm;
import com.vire.code.scenario.scenario.entity.form.AssignRoutePara;
import com.vire.code.scenario.scenario.entity.form.DeDistributeRoutePara;
import com.vire.code.scenario.scenario.entity.form.RouteAddForm;
import com.vire.code.scenario.scenario.entity.vo.RouteVo;
import com.vire.code.scenario.scenario.service.IRouteService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 路线表 前端控制器
 * </p>
 *
 * @author vire
 * @date 2024-05-11 09:52:09
 */
@RestController
@Api(tags = "路径", value = "路径")
@RequestMapping("/route")
public class RouteController {

    @Autowired
    private IRouteService routeService;


    /**
     * 废弃接口，分配路径到平台
     */
    @ApiOperation(value = "废弃接口，分配路径到平台", hidden = true)
    @PostMapping("/assignRoute")
    public Result<String> assignRoute(@Validated @RequestBody AssignRoutePara assignRoutePara) {
        routeService.assignRoute(assignRoutePara);
        return Result.success("分配成功");
    }

    /**
     * 废弃接口，取消分配路径
     */
    @ApiOperation(value = "废弃接口，取消分配路径", hidden = true)
    @PostMapping("/deDistribute")
    public Result<String> deDistribute(@Validated @RequestBody DeDistributeRoutePara para) {
        routeService.deDistribute(para);
        return Result.success("取消分配成功");
    }


    /**
     * 新增路径
     */
    @ApiOperation(value = "新增路径")
    @PostMapping("/add")
    public Result<String> add(@Validated @RequestBody RouteAddForm routeAddForm) {
        routeService.saveRoute(routeAddForm);
        return Result.success("新增成功");
    }

    /**
     * 修改路径
     */
    @ApiOperation(value = "修改路径")
    @PostMapping("/edit")
    public Result<String> edit(@Validated @RequestBody RouteEditForm editForm) {
        routeService.editRoute(editForm);
        return Result.success("编辑成功");
    }


    /**
     * 查询平台路线
     */
    @ApiOperation(value = "查询平台路线", notes = "查询平台路线")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @GetMapping("/getRouteInfo/{scenarioId}")
    public Result<List<RouteVo>> getRouteInfo(@RequestParam String scenarioEditId, @PathVariable String scenarioId) {
        List<RouteVo> routeInfo = routeService.getRouteInfo(scenarioEditId);
        return Result.success(routeInfo);
    }

    /**
     * 删除全局路径
     */
    @ApiOperation(value = "删除全局路径")
    @PostMapping("/delete")
    public Result<String> deleteRoute(@RequestParam String scenarioEditId,
                                      @RequestParam String routeName) {
        routeService.deleteRoute(scenarioEditId, routeName);
        return Result.success("删除成功");
    }

    /**
     * 删除平台路径
     */
    @ApiOperation(value = "删除平台路径")
    @PostMapping("/deletePlatformRoute")
    public Result<String> deletePlatformRoute(@RequestParam String scenarioEditId,
                                              @RequestParam String platformName) {
        routeService.deletePlatformRoute(scenarioEditId, platformName);
        return Result.success("删除成功");
    }


}
