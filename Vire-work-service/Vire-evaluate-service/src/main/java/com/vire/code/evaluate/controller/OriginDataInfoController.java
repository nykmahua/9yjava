package com.vire.code.evaluate.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.form.OriginDataInfoCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataInfoModifyRequest;
import com.vire.code.evaluate.entity.vo.OriginDataInfoVo;
import com.vire.code.evaluate.service.IOriginDataInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 原始数据项信息服务
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@RestController
@Api(tags = "原始数据项信息服务", value = "原始数据项信息服务")
@RequestMapping("/origin-data-info")
public class OriginDataInfoController {

    @Autowired
    private IOriginDataInfoService originDataInfoService;

    @GetMapping("/{id}")
    @ApiOperation(value = "获取原始数据项信息", notes = "根据想定ID获取原始数据项信息")
    public Result<OriginDataInfoVo> getById(@ApiParam(value = "原始数据项信息ID") @PathVariable long id) {
        OriginDataInfoVo originDataInfo = originDataInfoService.getById(id);
        return Result.success(originDataInfo);
    }

    @PostMapping("")
    @ApiOperation(value = "创建原始数据项信息")
    public Result<Long> create(@Validated @RequestBody OriginDataInfoCreateRequest request) {
        Long id = originDataInfoService.create(request);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改原始数据项信息")
    public Result<?> modify(@ApiParam(value = "原始数据项信息ID") @PathVariable long id,
                            @Validated @RequestBody OriginDataInfoModifyRequest request) {
        originDataInfoService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除原始数据项信息")
    public Result<?> remove(@ApiParam(value = "原始数据项信息ID") @PathVariable long id) {
        originDataInfoService.remove(id);
        return Result.success();
    }

}
