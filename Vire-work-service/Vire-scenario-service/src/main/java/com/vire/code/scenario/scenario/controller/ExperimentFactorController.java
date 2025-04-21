package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.AddExperimentFactorPara;
import com.vire.code.scenario.scenario.entity.form.EditExperimentFactorPara;
import com.vire.code.scenario.scenario.service.IExperimentFactorService;
import com.vire.code.scenario.scenario.entity.form.GenerateExperimentFactorDataPara;
import com.vire.code.scenario.scenario.entity.vo.ExperimentFactorFullVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentParamListVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public Result<String> deleteFactorFromDesign(@RequestParam Long factorId) {
        factorService.deleteFactorFromDesign(factorId);
        return Result.success("删除成功");
    }


    @ApiOperation(value = "根据设计方法及参数生成数据")
    @PostMapping("/generateData")
    public Result<List<Double>> generateData(@Validated @RequestBody GenerateExperimentFactorDataPara para) {

        List<Double> data = factorService.generateData(para.getFactorId(), para.getMethod(), para.getMethodPara());
        return Result.success(data);
    }

    @ApiOperation(value = "设置因子设计方法及参数，生成数据")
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


}
