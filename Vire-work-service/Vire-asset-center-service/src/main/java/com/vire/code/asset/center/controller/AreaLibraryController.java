package com.vire.code.asset.center.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.asset.center.entity.form.area.*;
import com.vire.code.asset.center.entity.model.AreaLibrary;
import com.vire.code.entity.vo.Result;
import com.vire.code.asset.center.entity.vo.area.AreaLibraryVO;
import com.vire.code.asset.center.service.IAreaLibraryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * <p>
 * 全局区域规划表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@RestController
@Api(tags = "区域库服务", value = "区域库服务")
@RequestMapping("/area-library")
public class AreaLibraryController {

    @Resource
    private IAreaLibraryService areaLibraryService;

    @GetMapping("/page")
    @ApiOperation(value = "获取区域库列表-分页")
    public Result<Page<AreaLibraryVO>> selectPage(Page<AreaLibrary> page, AreaLibrarySearchForm areaLibrarySearchForm) {
        return Result.success(areaLibraryService.selectPage(page,areaLibrarySearchForm));
    }

    @GetMapping
    @ApiOperation(value = "获取区域库列表")
    public Result<List<AreaLibraryVO>> list(AreaLibrarySearchForm areaLibrarySearchForm) {
        return Result.success(areaLibraryService.list(areaLibrarySearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存区域库")
    public Result<?> create(@Valid @RequestBody AreaLibraryAddForm areaLibraryAddForm) {
        areaLibraryService.create(areaLibraryAddForm);
        return Result.success();
    }

    @PostMapping("/save-area-plan-grid")
    @ApiOperation(value = "保存区域库-网格")
    public Result<?> saveAreaPlanGrid(@Valid @RequestBody AreaLibraryAddGridForm areaLibraryAddGridForm) {
        areaLibraryService.saveAreaPlanGrid(areaLibraryAddGridForm);
        return Result.success();
    }

    @PutMapping("/edit-area-plan-grid")
    @ApiOperation(value = "编辑区域库-网格")
    public Result<?> editAreaPlanGrid(@Valid @RequestBody AreaLibraryAddGridForm areaLibraryAddGridForm) {
        areaLibraryService.editAreaPlanGrid(areaLibraryAddGridForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改区域库")
    public Result<?> update(@Valid @RequestBody AreaLibraryEditForm areaPlanEditForm) {
        areaLibraryService.update(areaPlanEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除区域库")
    public Result<?> delete(@Valid @RequestBody AreaLibraryDeleteForm areaLibraryDeleteForm) {
        areaLibraryService.delete(areaLibraryDeleteForm);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除区域库")
    public Result<?> deleteBatch(@RequestBody AreaLibraryDeleteForm areaLibraryDeleteForm) {
        areaLibraryService.deleteBatch(areaLibraryDeleteForm);
        return Result.success();
    }

}
