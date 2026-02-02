package com.vire.code.asset.center.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.asset.center.entity.form.area.AreaLibraryAddForm;
import com.vire.code.asset.center.entity.form.area.AreaLibraryAddGridForm;
import com.vire.code.asset.center.entity.form.area.AreaLibraryEditForm;
import com.vire.code.asset.center.entity.form.area.AreaLibrarySearchForm;
import com.vire.code.asset.center.entity.form.port.PortLibraryAddForm;
import com.vire.code.asset.center.entity.form.port.PortLibraryDeleteForm;
import com.vire.code.asset.center.entity.form.port.PortLibraryEditForm;
import com.vire.code.asset.center.entity.form.port.PortLibrarySearchForm;
import com.vire.code.asset.center.entity.model.AirportLibrary;
import com.vire.code.asset.center.entity.model.PortLibrary;
import com.vire.code.asset.center.entity.vo.airport.AirportLibraryVO;
import com.vire.code.asset.center.entity.vo.area.AreaLibraryVO;
import com.vire.code.asset.center.entity.vo.port.PortLibraryVO;
import com.vire.code.asset.center.service.IPortLibraryService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 港口库表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-21 16:43:23
 */
@RestController
@Api(tags = "港口库表服务", value = "港口库表服务")
@RequestMapping("/port-library")
@Validated
public class PortLibraryController {

    @Resource
    private IPortLibraryService portLibraryService;

    @GetMapping("/page")
    @ApiOperation(value = "获取港口库列表-分页")
    public Result<Page<PortLibraryVO>> selectPage(Page<PortLibrary> page,  PortLibrarySearchForm portLibrarySearchForm) {
        return Result.success(portLibraryService.selectPage(page,portLibrarySearchForm));
    }

    @GetMapping
    @ApiOperation(value = "获取港口库列表")
    public Result<List<PortLibraryVO>> list(PortLibrarySearchForm portLibrarySearchForm) {
        return Result.success(portLibraryService.list(portLibrarySearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存港口库")
    public Result<?> create(@Valid @RequestBody PortLibraryAddForm portLibraryAddForm) {
        portLibraryService.create(portLibraryAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改港口库")
    public Result<?> update(@Valid @RequestBody PortLibraryEditForm portLibraryEditForm) {
        portLibraryService.update(portLibraryEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除港口库")
    public Result<?> delete(@RequestParam(value = "id")Long id) {
        portLibraryService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除港口库")
    public Result<?> deleteBatch(@Valid @RequestBody PortLibraryDeleteForm portLibraryDeleteForm) {
        portLibraryService.deleteBatch(portLibraryDeleteForm);
        return Result.success();
    }

    @PostMapping("/import-excel")
    @ApiOperation(value = "导入港口库")
    public Result<?> importExcel(@RequestParam(value = "file") MultipartFile file) {
        portLibraryService.importExcel(file);
        return Result.success();
    }

}
