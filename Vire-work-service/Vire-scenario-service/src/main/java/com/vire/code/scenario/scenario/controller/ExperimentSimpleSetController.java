package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.vo.ExperimentSimpleSetVo;
import com.vire.code.scenario.scenario.entity.form.SimpleSetCreateFreePara;
import com.vire.code.scenario.scenario.entity.form.SimpleSetCreateFullDesignPara;
import com.vire.code.scenario.scenario.service.IExperimentSimpleSetService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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

    @ApiOperation(value = "创建样本集-自由设计")
    @PostMapping("/createSimpleSetFreeDesign")
    public Result<ExperimentSimpleSetVo> createSimpleSetFreeDesign(@Validated @RequestBody SimpleSetCreateFreePara para) {

        ExperimentSimpleSetVo vo = simpleSetService.createSimpleSetFreeDesign(para);

        return Result.success(vo);
    }


}
