package com.vire.code.asset.center.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.asset.center.entity.model.EnvironmentCnData;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataSearchRequest;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataSaveRequest;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataEditRequest;
import com.vire.code.asset.center.entity.form.environment.data.EnvironmentCnDataDeleteRequest;
import com.vire.code.asset.center.entity.vo.environment.data.EnvironmentCnDataVO;
import com.vire.code.asset.center.entity.vo.environment.data.EnvironmentCnDataInfoVO;
import com.vire.code.asset.center.service.IEnvironmentCnDataService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * <p>
 * 环境数据服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-04-22 13:48:47
 */
@RestController
@Api(tags = "环境数据服务", value = "环境数据服务")
@RequestMapping("/environment-cn-data")
@Validated
public class EnvironmentCnDataController {

    @Resource
    private IEnvironmentCnDataService environmentCnDataService;

    @GetMapping("/page")
    @ApiOperation(value = "获取环境数据列表-分页")
    public Result<Page<EnvironmentCnDataVO>> selectPage(Page<EnvironmentCnData> page,EnvironmentCnDataSearchRequest searchRequest) {
        return Result.success(environmentCnDataService.selectPage(page,searchRequest));
    }

    @GetMapping
    @ApiOperation(value = "获取环境数据列表")
    public Result<List<EnvironmentCnDataVO>> list(EnvironmentCnDataSearchRequest searchRequest) {
        List<EnvironmentCnDataVO> environmentCnDataList = environmentCnDataService.list(searchRequest);
        return Result.success(environmentCnDataList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取环境数据")
    public Result<EnvironmentCnDataInfoVO> getInfo(@ApiParam(value = "环境数据ID") @RequestParam(value = "id") Long id) {
        EnvironmentCnDataInfoVO environmentCnData = environmentCnDataService.getInfo(id);
        return Result.success(environmentCnData);
    }

    @PostMapping
    @ApiOperation(value = "创建环境数据")
    public Result<Long> create(@Valid @RequestBody EnvironmentCnDataSaveRequest saveRequest) {
        return Result.success( environmentCnDataService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改环境数据")
    public Result<?> update(@Valid @RequestBody EnvironmentCnDataEditRequest editRequest) {
        environmentCnDataService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除环境数据")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        environmentCnDataService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除环境数据")
    public Result<?> deleteBatch(@Valid @RequestBody EnvironmentCnDataDeleteRequest deleteRequest) {
        environmentCnDataService.deleteBatch(deleteRequest);
        return Result.success();
    }
}
