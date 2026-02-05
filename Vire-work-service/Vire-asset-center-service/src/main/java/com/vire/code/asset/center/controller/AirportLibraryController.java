package com.vire.code.asset.center.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryAddForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryDeleteForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibraryEditForm;
import com.vire.code.asset.center.entity.form.airport.AirportLibrarySearchForm;
import com.vire.code.asset.center.entity.model.AirportLibrary;
import com.vire.code.asset.center.entity.vo.airport.AirportLibraryVO;
import com.vire.code.asset.center.service.IAirportLibraryService;
import com.vire.code.base.utils.StreamResponseUtils;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 机场库表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-21 16:43:23
 */
@RestController
@Api(tags = "机场库表服务", value = "机场库表服务")
@RequestMapping("/airport-library")
public class AirportLibraryController {

    @Resource
    private IAirportLibraryService airportLibraryService;

    @GetMapping("/page")
    @ApiOperation(value = "获取机场库列表-分页")
    public Result<Page<AirportLibraryVO>> selectPage(Page<AirportLibrary> page, AirportLibrarySearchForm airportLibrarySearchForm) {
        return Result.success(airportLibraryService.selectPage(page,airportLibrarySearchForm));
    }

    @GetMapping
    @ApiOperation(value = "获取机场库列表")
    public Result<List<AirportLibraryVO>> list(AirportLibrarySearchForm airportLibrarySearchForm) {
        return Result.success(airportLibraryService.list(airportLibrarySearchForm));
    }

    @GetMapping("stream-list")
    @ApiOperation(value = "获取机场库列表-流式")
    public ResponseEntity<StreamingResponseBody> streamList(AirportLibrarySearchForm airportLibrarySearchForm) {
        return StreamResponseUtils.buildStreamResponse((pageNum,pageSize) -> {
           Page<AirportLibrary> page = new Page<>(pageNum,pageSize);
            Page<AirportLibraryVO> airportLibraryVOPage = airportLibraryService.selectPage(page, airportLibrarySearchForm);
            return airportLibraryVOPage.getRecords();
        });
    }

    @PostMapping
    @ApiOperation(value = "保存机场库")
    public Result<?> create(@Valid @RequestBody AirportLibraryAddForm airportLibraryAddForm) {
        airportLibraryService.create(airportLibraryAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改机场库")
    public Result<?> update(@Valid @RequestBody AirportLibraryEditForm airportLibraryEditForm) {
        airportLibraryService.update(airportLibraryEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除机场库")
    public Result<?> delete(@RequestParam(value = "id")Long id) {
        airportLibraryService.delete(id);
        return Result.success();
    }

    @DeleteMapping("delete-batch")
    @ApiOperation(value = "批量删除机场库")
    public Result<?> deleteBatch(@Valid @RequestBody AirportLibraryDeleteForm airportLibraryDeleteForm) {
        airportLibraryService.deleteBatch(airportLibraryDeleteForm);
        return Result.success();
    }


    @PostMapping("/import-excel")
    @ApiOperation(value = "导入机场库")
    public Result<?> importExcel(@RequestParam(value = "file") MultipartFile file) {
        airportLibraryService.importExcel(file);
        return Result.success();
    }

}
