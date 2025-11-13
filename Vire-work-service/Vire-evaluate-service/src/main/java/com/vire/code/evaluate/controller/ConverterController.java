package com.vire.code.evaluate.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.form.ConverterCreateRequest;
import com.vire.code.evaluate.entity.form.ConverterModifyRequest;
import com.vire.code.evaluate.entity.vo.ConverterVo;
import com.vire.code.evaluate.service.IConverterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 数据转换器服务
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:21:06
 */
@RestController
@Api(tags = "数据转换器服务", value = "数据转换器服务")
@RequestMapping("/converter")
public class ConverterController {

    @Autowired
    private IConverterService converterService;

    @GetMapping("")
    @ApiOperation(value = "获取数据转换器列表", notes = "获取数据转换器列表")
    public Result<List<ConverterVo>> getList() {
        List<ConverterVo> converterList = converterService.getList();
        return Result.success(converterList);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取数据转换器", notes = "根据想定ID获取数据转换器")
    public Result<ConverterVo> getById(@ApiParam(value = "数据转换器ID") @PathVariable long id) {
        ConverterVo converter = converterService.
                getById(id);
        return Result.success(converter);
    }

    @PostMapping("")
    @ApiOperation(value = "创建数据转换器")
    public Result<Long> create(@Validated @RequestBody ConverterCreateRequest request) {
        Long id = converterService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改数据转换器")
    public Result<?> modify(@ApiParam(value = "数据转换器ID") @PathVariable long id,
                            @Validated @RequestBody ConverterModifyRequest request) {
        converterService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除数据转换器")
    public Result<?> remove(@ApiParam(value = "数据转换器ID") @PathVariable long id) {
        converterService.remove(id);
        return Result.success();
    }

}
