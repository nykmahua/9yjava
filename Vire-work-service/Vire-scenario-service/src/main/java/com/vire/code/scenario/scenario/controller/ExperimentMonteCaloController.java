package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.ExperimentMonteCaloSaveRequest;
import com.vire.code.scenario.scenario.entity.vo.ExperimentMonteCaloInfoVO;
import com.vire.code.scenario.scenario.service.IExperimentMonteCaloService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 实验设计蒙特卡洛参数服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-28 10:21:06
 */
@RestController
@Api(tags = "实验设计蒙特卡洛参数服务", value = "实验设计蒙特卡洛参数服务")
@RequestMapping("/experiment-monte-calo")
@Validated
public class ExperimentMonteCaloController {

    @Resource
    private IExperimentMonteCaloService experimentMonteCaloService;

    @GetMapping("/get-info")
    @ApiOperation(value = "获取实验设计蒙特卡洛参数")
    public Result<ExperimentMonteCaloInfoVO> getInfo(@ApiParam(value = "实验方案ID") @RequestParam(value = "designId") Long designId,
                                                     @ApiParam(value = "想定ID")@RequestParam(value = "scenarioId") Long scenarioId) {
        ExperimentMonteCaloInfoVO experimentMonteCalo = experimentMonteCaloService.getInfo(designId,scenarioId);
        return Result.success(experimentMonteCalo);
    }

    @PostMapping
    @ApiOperation(value = "新增/修改实验设计蒙特卡洛参数")
    public Result<?> saveOrUpdate(@Valid @RequestBody ExperimentMonteCaloSaveRequest saveRequest) {
        experimentMonteCaloService.saveOrUpdate(saveRequest);
        return Result.success();
    }

}
