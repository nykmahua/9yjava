package com.vire.code.scenario.scenario.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.func.LambdaUtil;
import com.vire.code.base.common.ResultPage;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ExperimentSimpleSet;
import com.vire.code.scenario.scenario.entity.vo.ExperimentSimpleSetVo;
import com.vire.code.scenario.scenario.service.IExperimentSimpleSetService;
import com.vire.code.scenario.scenario.service.provider.ExperimentSimpleSetProvider;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 8:45
 */
@Api(value = "实验样本", tags = "实验样本")
@RestController
@RequestMapping("/experimentSimpleSet")
public class ExperimentSimpleSetController {

    @Autowired
    private IExperimentSimpleSetService simpleSetService;
    @Autowired
    private ExperimentSimpleSetProvider simpleSetProvider;

    @ApiOperation(value = "查询方案详情")
    @GetMapping("/getById")
    public Result<ExperimentSimpleSetVo> getById(@RequestParam Long simpleSetId) {
        ExperimentSimpleSet simpleSet = simpleSetProvider.lambdaQuery()
                .select(ExperimentSimpleSet.class, info -> !info.getColumn().equals(LambdaUtil.getFieldName(ExperimentSimpleSet::getData)))
                .eq(ExperimentSimpleSet::getId, simpleSetId)
                .one();
        ExperimentSimpleSetVo vo = BeanUtil.copyProperties(simpleSet, ExperimentSimpleSetVo.class);
        return Result.success(vo);
    }

    @ApiOperation(value = "方案id查询所有样本集合")
    @GetMapping("/getSimpleSetInfoListByDesignId")
    public Result<List<ExperimentSimpleSetVo>> getSimpleSetInfoListByDesignId(@RequestParam Long designId) {
        List<ExperimentSimpleSetVo> vo = simpleSetService.getSimpleSetInfoListByDesignId(designId);
        return Result.success(vo);
    }

    @ApiOperation(value = "样本id查询分页样本数据")
    @GetMapping("/getPagedSimpleSetById")
    public Result<ResultPage<Map<String, Object>>> getPagedSimpleSetById(@RequestParam @ApiParam(value = "数据集id", required = true) Long simpleSetId,
                                                                         @RequestParam @ApiParam(value = "分页页码", required = true) Long current,
                                                                         @RequestParam @ApiParam(value = "分页大小", required = true) Long size) {
        ResultPage<Map<String, Object>> resultPage = simpleSetService.getPagedSimpleSetById(simpleSetId, current, size);
        return Result.success(resultPage);
    }

    @ApiOperation(value = "创建样本集-大样本随机实验")
    @PostMapping("/createSimpleSetRandomMultiSimple")
    public Result<ExperimentSimpleSetVo> createSimpleSetRandomMultiSimple(@Validated @RequestBody SimpleSetRandomMultiSimplePara para) {
        ExperimentSimpleSetVo vo = simpleSetService.createSimpleSetRandomMultiSimple(para);
        return Result.success(vo);
    }

    @ApiOperation(value = "创建样本集-大样本随机实验")
    @PostMapping("/createSimpleSetRandomMultiSimpleNew")
    public Result<ExperimentSimpleSetVo> createSimpleSetRandomMultiSimpleNew(@Validated @RequestBody SimpleSetRandomMultiSimplePara para) {
        ExperimentSimpleSetVo vo = simpleSetService.createSimpleSetRandomMultiSimpleNew(para);
        return Result.success(vo);
    }


    @ApiOperation(value = "方案id查询样本")
    @GetMapping("/getSimpleSetByDesignId")
    public Result<ExperimentSimpleSetVo> getSimpleSetByDesignId(@RequestParam Long designId) {
        ExperimentSimpleSetVo vo = simpleSetService.getSimpleSetByDesignId(designId);
        return Result.success(vo);
    }


    @ApiOperation(value = "创建样本集-全面设计")
    @PostMapping("/createSimpleSetFullDesign")
    public Result<ExperimentSimpleSetVo> createSimpleSetFullDesign(@Validated @RequestBody SimpleSetCreateFullDesignPara para) {
        ExperimentSimpleSetVo vo = simpleSetService.createSimpleSetFullDesign(para);
        return Result.success(vo);
    }


    @ApiOperation(value = "创建样本集-响应曲面设计")
    @PostMapping("/createSimpleSetResponseSurface")
    public Result<ExperimentSimpleSetVo> createSimpleSetResponseSurface(@Validated @RequestBody SimpleSetResponseSurfacePara para) {
        ExperimentSimpleSetVo vo = simpleSetService.createSimpleSetResponseSurface(para);
        return Result.success(vo);
    }

    @ApiOperation(value = "创建样本集-自由设计")
    @PostMapping("/createSimpleSetFreeDesign")
    public Result<ExperimentSimpleSetVo> createSimpleSetFreeDesign(@Validated @RequestBody SimpleSetCreateFreePara para) {
        ExperimentSimpleSetVo vo = simpleSetService.createSimpleSetFreeDesign(para);
        return Result.success(vo);
    }

    @ApiOperation(value = "创建样本集-拉丁超立方设计")
    @PostMapping("/createSimpleSetLatinHyperCubeDesign")
    public Result<ExperimentSimpleSetVo> createSimpleSetLatinHyperCubeDesign(@Validated @RequestBody SimpleSetCreateLatinHyperCubePara para) {
        ExperimentSimpleSetVo vo = simpleSetService.createSimpleSetLatinHyperCubeDesign(para);
        return Result.success(vo);
    }

    @ApiOperation(value = "创建样本集-网格设计")
    @PostMapping("/createSimpleSetGridDesign")
    public Result<ExperimentSimpleSetVo> createSimpleSetGridDesign(@Validated @RequestBody SimpleSetCreateGridPara para) {
        ExperimentSimpleSetVo vo = simpleSetService.createSimpleSetGridDesign(para);
        return Result.success(vo);
    }

    @ApiOperation(value = "删除样本实验")
    @GetMapping("/deleteDesign")
    public Result<?> deleteDesign(@RequestParam("simpleSetId") Long simpleSetId, @RequestParam("index") Integer index) {
        simpleSetService.deleteDesign(simpleSetId, index);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "更新样本实验")
    @GetMapping("/updateDesign")
    public Result<?> updateDesign(@RequestParam("simpleSetId") Long simpleSetId) {
        simpleSetService.updateDesign(simpleSetId);
        return Result.success("更新成功");
    }

    @ApiOperation(value = "样本id查询分页样本数据-想定")
    @PostMapping("/getPagedSimpleSetByIdAndScenario")
    public Result<ResultPage<Map<String, Object>>> getPagedSimpleSetByIdAndScenario(@Validated @RequestBody SimpleSetScenarioPara para) {
        ResultPage<Map<String, Object>> resultPage = simpleSetService.getPagedSimpleSetByIdAndScenario(para);
        return Result.success(resultPage);
    }
}
