package com.vire.code.evaluate.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.form.OriginDataCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataModifyRequest;
import com.vire.code.evaluate.entity.vo.OriginDataVo;
import com.vire.code.evaluate.service.IOriginDataService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 原始数据服务
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@RestController
@Api(tags = "原始数据服务", value = "原始数据服务")
@RequestMapping("/origin-data")
public class OriginDataController {

    @Autowired
    private IOriginDataService originDataService;

    @GetMapping("/{id}")
    @ApiOperation(value = "获取原始数据", notes = "根据想定ID获取原始数据")
    public Result<OriginDataVo> getById(@ApiParam(value = "原始数据ID") @PathVariable long id) {
        OriginDataVo originData = originDataService.getById(id);
        return Result.success(originData);
    }

    @PostMapping("")
    @ApiOperation(value = "创建原始数据")
    public Result<Long> create(@Validated @RequestBody OriginDataCreateRequest request) {
        Long id = originDataService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改原始数据")
    public Result<?> modify(@ApiParam(value = "原始数据ID") @PathVariable long id,
                            @Validated @RequestBody OriginDataModifyRequest request) {
        originDataService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除原始数据")
    public Result<?> remove(@ApiParam(value = "原始数据ID") @PathVariable long id) {
        originDataService.remove(id);
        return Result.success();
    }

}
