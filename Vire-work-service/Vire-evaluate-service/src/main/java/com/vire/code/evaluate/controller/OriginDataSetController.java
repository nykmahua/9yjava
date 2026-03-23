package com.vire.code.evaluate.controller;

import com.vire.code.base.common.ResultPage;
import com.vire.code.base.entity.form.PageQuery;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.para.MinioFileInfoGetRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.XResult;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.form.*;
import com.vire.code.evaluate.entity.vo.OriginDataInfoVo;
import com.vire.code.evaluate.entity.vo.OriginDataSetTableVo;
import com.vire.code.evaluate.entity.vo.OriginDataSetVo;
import com.vire.code.evaluate.entity.vo.OriginDataVo;
import com.vire.code.evaluate.service.IOriginDataInfoService;
import com.vire.code.evaluate.service.IOriginDataService;
import com.vire.code.evaluate.service.IOriginDataSetService;
import com.vire.code.exception.ServiceException;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * <p>
 * 原始数据集服务
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@RestController
@Api(tags = "原始数据集服务", value = "原始数据集服务")
@RequestMapping("/origin-data-set")
public class OriginDataSetController {

    private final IOriginDataSetService originDataSetService;

    private final IOriginDataInfoService originDataInfoService;

    private final IOriginDataService originDataService;

    private final MinioFeignClient minioFeignClient;

    public OriginDataSetController(IOriginDataSetService originDataSetService,
                                   IOriginDataInfoService originDataInfoService,
                                   IOriginDataService originDataService,
                                   MinioFeignClient minioFeignClient) {
        this.originDataSetService = originDataSetService;
        this.originDataInfoService = originDataInfoService;
        this.originDataService = originDataService;
        this.minioFeignClient = minioFeignClient;
    }

    @GetMapping("")
    @ApiOperation(value = "获取原始数据集列表", notes = "获取原始数据集列表")
    public Result<List<OriginDataSetVo>> getList() {
        List<OriginDataSetVo> originDataSetList = originDataSetService.getList();
        return Result.success(originDataSetList);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取原始数据集", notes = "根据想定ID获取原始数据集")
    public Result<OriginDataSetVo> getById(@ApiParam(value = "原始数据集ID") @PathVariable long id) {
        OriginDataSetVo originDataSet = originDataSetService.getById(id);
        return Result.success(originDataSet);
    }

    @GetMapping("/{id}/data")
    @ApiOperation(value = "获取原始数据集数据", notes = "根据想定ID获取获取原始数据集数据")
    public Result<OriginDataSetTableVo> getData(@ApiParam(value = "原始数据集ID") @PathVariable long id,
                                                PageQuery pageQuery) {
        OriginDataSetTableVo table = originDataSetService.getData(id, pageQuery);
        return Result.success(table);
    }

    @GetMapping("/{id}/data-info")
    @ApiOperation(value = "获取原始数据集数据项")
    public Result<List<OriginDataInfoVo>> getOriginDataInfo(@ApiParam(value = "原始数据集ID") @PathVariable long id) {
        List<OriginDataInfoVo> originDataInfoVoList = originDataInfoService.getList(id);
        return Result.success(originDataInfoVoList);
    }

    @GetMapping("/{id}/data-info/{dataInfoId}/data")
    @ApiOperation(value = "获取原始数据集数据项数据")
    public Result<ResultPage<OriginDataVo>> getOriginData(@ApiParam(value = "原始数据集ID") @PathVariable long id,
                                                          @ApiParam(value = "原始数据项ID") @PathVariable long dataInfoId,
                                                          OriginDataQueryRequest request) {
        ResultPage<OriginDataVo> originDataInfoVoList = originDataService.getList(id, dataInfoId, request);
        return Result.success(originDataInfoVoList);
    }

    @PostMapping("")
    @ApiOperation(value = "创建原始数据集")
    public Result<Long> create(@Validated @RequestBody OriginDataSetCreateRequest request) {
        Long id = originDataSetService.create(request);
        return Result.success(id);
    }

    @PostMapping("/import-data-set")
    @ApiOperation(value = "导入原始数据集")
    public Result<Long> importDataSet(@RequestPart("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ServiceException("上传文件不存在");
        }

        InputStream is = file.getInputStream();
        String filename = file.getOriginalFilename();
        if (StringUtils.isBlank(filename)) {
            throw new ServiceException("文件名称不可为空");
        }

        String dataSetName = filename.substring(0, filename.lastIndexOf("."));
        List<Long> ids = originDataSetService.importDataSet(is, filename, dataSetName);
        return Result.success(ids.get(0));
    }

    @PostMapping("/import-multi-data-set")
    @NoLogin
    @ApiOperation(value = "导入原始数据集")
    public void importMultiDataSets(@RequestBody MultiOriginDataSetImportRequest request) throws IOException {
        List<Long> fileIds = request.getFileIds();

        MinioFileInfoGetRequest fileInfoGetRequest = new MinioFileInfoGetRequest();
        fileInfoGetRequest.setIds(fileIds);

        List<MinioFileCommonVo> fileInfoList = XResult.unwrap(() ->
                minioFeignClient.infos2(fileInfoGetRequest), "获取文件信息失败");

        for (MinioFileCommonVo fileInfo : fileInfoList) {
            String originalName = fileInfo.getOriginalName();
            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String dataSetName = originalName.substring(0, originalName.lastIndexOf("."));
            dataSetName = dataSetName + "_" + time;
            InputStream input = minioFeignClient.downloadFile(fileInfo.getId());
            originDataSetService.importDataSet(input, originalName, dataSetName);
        }
    }

    @PostMapping("convert")
    @ApiOperation(value = "将原始数据集转换为评估数据集")
    public Result<Integer> convert(
            @Validated @RequestBody OriginDataSetConvertRequest request) {
        Integer evaluationDataSetId = originDataSetService.convert(request);
        return Result.success(evaluationDataSetId);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "修改原始数据集")
    public Result<?> modify(@ApiParam(value = "原始数据集ID") @PathVariable long id,
                            @Validated @RequestBody OriginDataSetModifyRequest request) {
        originDataSetService.modify(id, request);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除原始数据集")
    public Result<?> remove(@ApiParam(value = "原始数据集ID") @PathVariable long id) {
        originDataSetService.remove(id);
        return Result.success();
    }

}
