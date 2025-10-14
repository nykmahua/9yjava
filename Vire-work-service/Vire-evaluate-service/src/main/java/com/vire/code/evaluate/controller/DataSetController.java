package com.vire.code.evaluate.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.form.SaveSimulationDataCsvZipPara;
import com.vire.code.evaluate.service.IDataSetInfoService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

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

}
