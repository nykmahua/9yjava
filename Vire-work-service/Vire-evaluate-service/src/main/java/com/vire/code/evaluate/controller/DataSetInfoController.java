package com.vire.code.evaluate.controller;

import com.vire.code.base.common.ResultPage;
import com.vire.code.base.entity.form.PageQuery;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.form.DataSetInfoCreateRequest;
import com.vire.code.evaluate.entity.form.DataSetInfoModifyRequest;
import com.vire.code.evaluate.entity.form.DataSetQueryRequest;
import com.vire.code.evaluate.entity.form.EvaluationDataQueryRequest;
import com.vire.code.evaluate.entity.vo.*;
import com.vire.code.evaluate.service.IDataSetInfoService;
import com.vire.code.exception.ServiceException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;


/**
 * <p>
 * 数据集信息 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@RestController
@Api(tags = "数据集信息管理接口", value = "数据集信息管理接口")
@RequestMapping("/data-set-info")
public class DataSetInfoController {

    @Autowired
    private IDataSetInfoService dataSetInfoService;

    @GetMapping("/troopTree")
    @ApiOperation("获取数据集下的兵力树")
    public Result<List<TroopTreeVo>> troopTree(@RequestParam Integer dataSetId) {
        List<TroopTreeVo> list = dataSetInfoService.troopTree(dataSetId);
        return Result.success(list);
    }

    @GetMapping("/getAll")
    @ApiOperation("获取所有数据集（想定产生的数据集）")
    public Result<List<DataSetInfoVo>> getAll() {
        List<DataSetInfoVo> list = dataSetInfoService.getAll();
        return Result.success(list);
    }

    @GetMapping
    @ApiOperation("获取数据集列表")
    public Result<ResultPage<DataSetInfoVo>> query(DataSetQueryRequest request) {
        ResultPage<DataSetInfoVo> datasets = dataSetInfoService.query(request);
        return Result.success(datasets);
    }

    @GetMapping("/{id}/data")
    @ApiOperation(value = "获取评估数据集数据", notes = "根据想定ID获取获取评估数据集数据")
    public Result<EvaluationDataSetTableVo> getData(@ApiParam(value = "评估数据集ID") @PathVariable long id,
                                                PageQuery pageQuery) {
        EvaluationDataSetTableVo table = dataSetInfoService.getData(id, pageQuery);
        return Result.success(table);
    }

    @GetMapping("/{id}/data-info")
    @ApiOperation("获取数据集数据项")
    public Result<List<EvaluationDataInfoVo>> getEvaluationDataInfo(@ApiParam(value = "数据集ID") @PathVariable Integer id) {
        List<EvaluationDataInfoVo> dataInfoList = dataSetInfoService.getEvaluationDataInfo(id);
        return Result.success(dataInfoList);
    }

    @GetMapping("/{id}/data-info/{dataInfoId}/data")
    @ApiOperation("获取数据集数据")
    public Result<ResultPage<EvaluationDataVo>> getEvaluationData(
            @ApiParam(value = "数据集ID") @PathVariable Integer id,
            @ApiParam(value = "数据项ID") @PathVariable Integer dataInfoId,
            EvaluationDataQueryRequest request) {
        ResultPage<EvaluationDataVo> dataInfoList = dataSetInfoService.getEvaluationData(id, dataInfoId, request);
        return Result.success(dataInfoList);
    }

    @PostMapping
    @ApiOperation("创建数据集")
    public Result<Integer> create(@RequestBody DataSetInfoCreateRequest request) {
        Integer id = dataSetInfoService.create(request);
        return Result.success(id);
    }

    @PostMapping("/import")
    @ApiOperation(value = "导入数据集")
    public Result<Integer> importDataSet(@RequestPart MultipartFile file) throws IOException {
        InputStream input = file.getInputStream();
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new ServiceException("文件名称不可为空");
        }
        String name = filename.substring(0, filename.lastIndexOf("."));
        Integer id = dataSetInfoService.importDataset(input, name);
        return Result.success(id);
    }

    @PutMapping("/{id}")
    @ApiOperation("更新数据集")
    public Result<?> modify(
            @ApiParam(value = "数据集ID") @PathVariable Integer id,
            @RequestBody DataSetInfoModifyRequest request) {
        dataSetInfoService.modify(id, request);
        return Result.success(id);
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除数据集")
    public Result<?> remove(@ApiParam(value = "数据集ID") @PathVariable Integer id) {
        dataSetInfoService.remove(id);
        return Result.success(id);
    }

}
