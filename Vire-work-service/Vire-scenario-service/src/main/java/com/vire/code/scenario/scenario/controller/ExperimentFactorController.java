package com.vire.code.scenario.scenario.controller;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.map.MapUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.ExperimentFactorFullVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentParamListVo;
import com.vire.code.scenario.scenario.enums.experiment.ExperimentFactorMethod;
import com.vire.code.scenario.scenario.service.IExperimentFactorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 8:45
 */
@Api(value = "因子设计", tags = "因子设计")
@RestController
@RequestMapping("/factor")
public class ExperimentFactorController {

    @Autowired
    private IExperimentFactorService factorService;

    @ApiOperation(value = "获取参数树")
    @GetMapping("/getParamTree")
    public Result<List<TreeUtil.Node<Object>>> getParamTree(@RequestParam String scenarioEditId) {
        List<TreeUtil.Node<Object>> list = factorService.getParamTree(scenarioEditId);
        return Result.success(list);
    }


    @ApiOperation(value = "获取可选平台参数列表")
    @GetMapping("/getParamListFromPlatform")
    public Result<List<ExperimentParamListVo>> getParamListFromPlatform(@RequestParam String scenarioEditId,
                                                                        @RequestParam String startupFile,
                                                                        @RequestParam String platformName) {
        List<ExperimentParamListVo> list = factorService.getParamListFromPlatform(scenarioEditId, startupFile, platformName);
        return Result.success(list);
    }

    @ApiOperation(value = "获取宏参数")
    @GetMapping("/getMacroParamList")
    public Result<List<ExperimentParamListVo>> getMacroParamList(@RequestParam String scenarioEditId,
                                                                 @RequestParam String startupFile) {
        List<ExperimentParamListVo> list = factorService.getMacroParamList(scenarioEditId, startupFile);
        return Result.success(list);
    }

    @ApiOperation(value = "设置实验方案的所有因子")
    @PostMapping("/addAllFactorInDesign")
    public Result<String> addAllFactorInDesign(@Validated @RequestBody AddAllExperimentFactorPara para) {
        factorService.addAllFactorInDesign(para);
        return Result.success("添加成功");
    }

    @ApiOperation(value = "添加因子到实验方案")
    @PostMapping("/addFactorToDesign")
    public Result<String> addFactorToDesign(@Validated @RequestBody AddExperimentFactorPara para) {
        factorService.addFactorToDesign(para);
        return Result.success("添加成功");
    }

    @ApiOperation(value = "编辑因子")
    @PostMapping("/editFactorToDesign")
    public Result<String> editFactorToDesign(@Validated @RequestBody EditExperimentFactorPara para) {
        factorService.editFactorToDesign(para);
        return Result.success("编辑成功");
    }

    @ApiOperation(value = "删除因子")
    @PostMapping("/deleteFactorFromDesign")
    public Result<String> deleteFactorFromDesign(@RequestBody Map<String, Object> paraMap) {
        List<Long> factorIds = MapUtil.getQuietly(paraMap, "factorIds", new TypeReference<List<Long>>() {
        }, new ArrayList<>());
        factorService.deleteFactorFromDesign(factorIds);
        return Result.success("删除成功");
    }


    @ApiOperation(value = "根据设计方法及参数生成数据")
    @PostMapping("/generateData")
    public Result<double[]> generateData(@Validated @RequestBody GenerateExperimentFactorDataPara para) {
        ExperimentFactorMethod experimentFactorMethod = ExperimentFactorMethod.valueOf(para.getMethod());
        double[] data = factorService.generateData(para.getFactorId(), experimentFactorMethod, para.getMethodPara());
        return Result.success(data);
    }

    @ApiOperation(value = "设置普通因子设计方法及参数，将生成数据")
    @PostMapping("/setFactorDesign")
    public Result<String> setFactorDesign(@Validated @RequestBody List<GenerateExperimentFactorDataPara> paras) {
        factorService.setFactorsDesign(paras);
        return Result.success("成功");
    }


    @ApiOperation(value = "获取添加的实验因子表")
    @GetMapping("/getDesignFactors")
    public Result<List<ExperimentFactorFullVo>> getDesignFactors(@RequestParam Long designId) {
        List<ExperimentFactorFullVo> vos = factorService.getDesignFactors(designId);
        return Result.success(vos);
    }

    //---LC---
    @ApiOperation(value = "设置实验方案的所有因子")
    @PostMapping("/addAllFactorInDesignToLc")
    public Result<String> addAllFactorInDesignToLc(@Validated @RequestBody AddAllExperimentFactorParaToLc para) {
        factorService.addAllFactorInDesignToLc(para);
        return Result.success("添加成功");
    }

    @ApiOperation(value = "获取参数树")
    @GetMapping("/getParamTreeToLc")
    public Result<List<TreeUtil.Node<Object>>> getParamTreeToLc() {
        List<TreeUtil.Node<Object>> list = factorService.getParamTreeToLc();
        return Result.success(list);
    }

    @ApiOperation(value = "修改水平值数据")
    @PostMapping("/updateFactorDesignByData")
    public Result<String> updateFactorDesignByData(@Validated @RequestBody GenerateUpdateDataPara para) {
        factorService.updateFactorDesignByData(para);
        return Result.success("成功");
    }


    @ApiOperation(value = "获取想定参数")
    @GetMapping("/getMulitSampleScenarioParam")
    public Result<JsonNode> GetMulitSampleScenarioParam(@RequestParam String scenarioEditId) {
        return Result.success(factorService.getMulitSampleScenarioParam(scenarioEditId));
    }

}
