package com.vire.code.evaluate.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.form.ExcelDatasetUploadResponse;
import com.vire.code.evaluate.entity.form.SaveSimulationDataCsvZipPara;
import com.vire.code.evaluate.service.IDataSetInfoService;
import com.vire.code.exception.ServiceException;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

/**
 * 数据集接口
 *
 * @author limeijin@vire.cn
 * @since 2024/9/9 10:37
 */
@RestController
@RequestMapping("/dataSet")
@Api(value = "数据集接口，内部调用", tags = "数据集接口，内部调用")
public class DataSetController {

    @Autowired
    private IDataSetInfoService dataSetInfoService;

    @ApiOperation("保存仿真数据(内部接口)")
    @PostMapping("/saveSimulationData")
    @NoLogin
    public Result<String> saveSimulationData(@RequestBody List<JsonNode> simulationData) {
        if (CollectionUtil.isNotEmpty(simulationData)) {
            simulationData.forEach(a -> {
                dataSetInfoService.saveSimulationData(a);
            });
        }
        return Result.success("保存成功");
    }

//    @ApiOperation("保存仿真数据(内部接口)")
//    @PostMapping("/saveSimulationData")
//    @NoLogin
//    public Result<String> saveSimulationData(@RequestBody String simulationData) {
//        return Result.success("保存成功");
//    }

    @ApiOperation("保存仿真数据，通过压缩的csv文件(内部接口)")
    @PostMapping("/saveSimulationDataCsvZip")
    @NoLogin
    public Result<String> saveSimulationDataCsvZip(@Valid SaveSimulationDataCsvZipPara para) {
        dataSetInfoService.saveSimulationDataCsvZip(para);
        return Result.success("保存成功");
    }

    @ApiOperation("保存仿真数据，通过压缩的csv文件(内部接口)")
    @PostMapping("/saveSimulationDataCsvZip2")
    @NoLogin
    public Result<String> saveSimulationDataCsvZip2(@Valid SaveSimulationDataCsvZipPara para) throws IOException {
        dataSetInfoService.saveSimulationData(para);
        return Result.success("保存成功");
    }

    @ApiOperation("获取数据集数据项名称")
    @GetMapping("/{id}/data-item-names")
    @NoLogin
    public Result<Set<String>> getDataItemNames(@PathVariable Integer id) {
        Set<String> itemNames = dataSetInfoService.getDataSetItemNames(id);
        return Result.success(itemNames);
    }

    @ApiOperation("上传excel数据集")
    @PostMapping("/upload-excel-dataset")
    @NoLogin
    public Result<ExcelDatasetUploadResponse> uploadExcelDataset(@RequestPart("file") MultipartFile file) {
        ExcelDatasetUploadResponse response;
        try (InputStream is = file.getInputStream()) {
            response = dataSetInfoService.
                    uploadExcelDataset(is, file.getOriginalFilename());
        } catch (IOException e) {
            throw new ServiceException("上传失败");
        }
        return Result.success(response);
    }

}
