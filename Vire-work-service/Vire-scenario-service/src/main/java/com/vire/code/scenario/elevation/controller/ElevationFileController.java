package com.vire.code.scenario.elevation.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.elevation.entity.form.ElevationFileAssociateRequest;
import com.vire.code.scenario.elevation.entity.form.ElevationFileDisassociateRequest;
import com.vire.code.scenario.elevation.entity.form.ElevationFilePageRequest;
import com.vire.code.scenario.elevation.entity.vo.ElevationFileVO;
import com.vire.code.scenario.elevation.service.IElevationFileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@Validated
@RestController
@Api(tags = "高程文件管理")
@RequestMapping("/elevation-file")
public class ElevationFileController {

    @Resource
    private IElevationFileService elevationFileService;

    @ApiOperation("上传高程文件")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ElevationFileVO> upload(@RequestPart("file") MultipartFile file) {
        return Result.success(elevationFileService.upload(file));
    }

    @ApiOperation("分页查询高程文件列表")
    @PostMapping("/page")
    public Result<Page<ElevationFileVO>> page(@Validated @RequestBody ElevationFilePageRequest request) {
        return Result.success(elevationFileService.page(request));
    }

    @ApiOperation("关联高程文件和场景")
    @PostMapping("/associate")
    public Result<Void> associate(@Validated @RequestBody ElevationFileAssociateRequest request) {
        elevationFileService.associate(request);
        return Result.success();
    }

    @ApiOperation("解除高程文件与当前场景的关联")
    @DeleteMapping("/{id}/association")
    public Result<Void> disassociate(
            @ApiParam(value = "高程文件ID", required = true) @PathVariable Long id,
            @Validated @RequestBody ElevationFileDisassociateRequest request) {
        elevationFileService.disassociate(id, request);
        return Result.success();
    }

    @ApiOperation("删除高程文件")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(value = "高程文件ID", required = true) @PathVariable Long id) {
        elevationFileService.delete(id);
        return Result.success();
    }
}
