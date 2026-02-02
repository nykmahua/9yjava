package com.vire.code.asset.center.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.asset.center.entity.form.area.AreaLibrarySearchForm;
import com.vire.code.asset.center.entity.form.route.RouteLibraryDeleteForm;
import com.vire.code.asset.center.entity.model.AreaLibrary;
import com.vire.code.asset.center.entity.model.RouteLibrary;
import com.vire.code.asset.center.entity.vo.area.AreaLibraryVO;
import com.vire.code.entity.vo.Result;
import com.vire.code.asset.center.entity.form.route.RouteLibraryAddForm;
import com.vire.code.asset.center.entity.form.route.RouteLibraryEditForm;
import com.vire.code.asset.center.entity.form.route.RouteLibrarySearchForm;
import com.vire.code.asset.center.entity.vo.route.RouteLibraryVO;
import com.vire.code.asset.center.service.IRouteLibraryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 路径规划表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@RestController
@Api(tags = "路径库服务", value = "路径库服务")
@RequestMapping("/route-library")
public class RouteLibraryController {

    @Resource
    private IRouteLibraryService routeLibraryService;

    @GetMapping("/page")
    @ApiOperation(value = "获取路径库-分页")
    public Result<Page<RouteLibraryVO>> selectPage(Page<RouteLibrary> page,RouteLibrarySearchForm routeLibrarySearchForm) {
        return Result.success(routeLibraryService.selectPage(page,routeLibrarySearchForm));
    }

    @GetMapping
    @ApiOperation(value = "获取路径库列表")
    public Result<List<RouteLibraryVO>> list(RouteLibrarySearchForm routeLibrarySearchForm){
        return Result.success(routeLibraryService.list(routeLibrarySearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存路径库")
    public Result<?> create(@Valid @RequestBody RouteLibraryAddForm routeLibraryAddForm) {
        routeLibraryService.create(routeLibraryAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "编辑路径库")
    public Result<?> edit(@Valid @RequestBody RouteLibraryEditForm routeLibraryEditForm) {
        routeLibraryService.editRoutePlan(routeLibraryEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除路径库")
    public Result<?> delete(@Valid @RequestBody RouteLibraryDeleteForm routeLibraryDeleteForm) {
        routeLibraryService.delete(routeLibraryDeleteForm);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除路径库")
    public Result<?> deleteBatch(@RequestBody RouteLibraryDeleteForm routeLibraryDeleteForm) {
        routeLibraryService.deleteBatch(routeLibraryDeleteForm);
        return Result.success();
    }
}
