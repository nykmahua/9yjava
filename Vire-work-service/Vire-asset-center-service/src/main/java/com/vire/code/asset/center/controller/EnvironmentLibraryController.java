package com.vire.code.asset.center.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibraryDeleteRequest;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibraryEditRequest;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibrarySaveRequest;
import com.vire.code.asset.center.entity.form.environment.EnvironmentLibrarySearchRequest;
import com.vire.code.asset.center.entity.model.EnvironmentLibrary;
import com.vire.code.asset.center.entity.vo.environment.EnvironmentLibraryInfoVO;
import com.vire.code.asset.center.entity.vo.environment.EnvironmentLibraryVO;
import com.vire.code.asset.center.service.IEnvironmentLibraryService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 环境库服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-28 11:33:43
 */
@RestController
@Api(tags = "环境库服务", value = "环境库服务")
@RequestMapping("/environment-library")
@Validated
public class EnvironmentLibraryController {

    @Resource
    private IEnvironmentLibraryService environmentLibraryService;

    @GetMapping("/page")
    @ApiOperation(value = "获取环境库列表-分页")
    public Result<Page<EnvironmentLibraryVO>> selectPage(Page<EnvironmentLibrary> page, EnvironmentLibrarySearchRequest searchRequest) {
        return Result.success(environmentLibraryService.selectPage(page,searchRequest));
    }

    @GetMapping
    @ApiOperation(value = "获取环境库列表")
    public Result<List<EnvironmentLibraryVO>> list(EnvironmentLibrarySearchRequest searchRequest) {
        List<EnvironmentLibraryVO> environmentLibraryList = environmentLibraryService.list(searchRequest);
        return Result.success(environmentLibraryList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取环境库")
    public Result<EnvironmentLibraryInfoVO> getInfo(@ApiParam(value = "环境库ID") @RequestParam(value = "id") Long id) {
        EnvironmentLibraryInfoVO environmentLibrary = environmentLibraryService.getInfo(id);
        return Result.success(environmentLibrary);
    }

    @PostMapping
    @ApiOperation(value = "创建环境库")
    public Result<Long> create(@Valid @RequestBody EnvironmentLibrarySaveRequest saveRequest) {
        return Result.success(environmentLibraryService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改环境库")
    public Result<?> update(@Valid @RequestBody EnvironmentLibraryEditRequest editRequest) {
        environmentLibraryService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除环境库")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        environmentLibraryService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除环境库")
    public Result<?> deleteBatch(@Valid @RequestBody EnvironmentLibraryDeleteRequest environmentLibraryDeleteRequest) {
        environmentLibraryService.deleteBatch(environmentLibraryDeleteRequest);
        return Result.success();
    }

}
