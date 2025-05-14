package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.AddMetricsToDesignPara;
import com.vire.code.scenario.scenario.entity.form.DeleteUserMetricPara;
import com.vire.code.scenario.scenario.entity.form.SaveUserMetricPara;
import com.vire.code.scenario.scenario.entity.vo.MetricsInfoListVo;
import com.vire.code.scenario.scenario.entity.vo.MetricsInfoVo;
import com.vire.code.scenario.scenario.entity.vo.SimulationMetricsVo;
import com.vire.code.scenario.scenario.service.MetricsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 14:32
 */
@RestController
@RequestMapping("/metrics")
@Api(value = "仿真指标采集", tags = "仿真指标采集")
public class MetricsController {

    @Autowired
    private MetricsService metricsService;

    @ApiOperation("获取可选指标列表")
    @GetMapping("/getMetricsList")
    public Result<List<MetricsInfoListVo>> getMetricsList() {
        List<MetricsInfoListVo> metricsList = metricsService.getMetricsList();
        return Result.success(metricsList);
    }

    @ApiOperation("获取实验设计添加的指标")
    @GetMapping("/getAddedExperimentDesignMetrics")
    public Result<List<SimulationMetricsVo>> getAddedExperimentDesignMetrics(@RequestParam @ApiParam("实验设计ID") Long designId) {
        List<SimulationMetricsVo> metricsList = metricsService.getAddedExperimentDesignMetrics(designId);
        return Result.success(metricsList);
    }

    @ApiOperation("给实验设计添加指标")
    @PostMapping("/addMetricsToDesign")
    public Result<String> addMetricsToDesign(@Valid @RequestBody AddMetricsToDesignPara para) {
        metricsService.addMetricsToDesign(para);
        return Result.success("成功");
    }


    @ApiOperation("获取系统内建指标")
    @GetMapping("/getBuildInMetrics")
    public Result<List<MetricsInfoListVo>> getBuildInMetrics() {
        List<MetricsInfoListVo> metricsList = metricsService.getBuildInMetrics();
        return Result.success(metricsList);
    }

    @ApiOperation("获取用户自定义指标")
    @GetMapping("/getUserMetrics")
    public Result<List<MetricsInfoListVo>> getUserMetrics() {
        List<MetricsInfoListVo> metricsList = metricsService.getUserMetrics();
        return Result.success(metricsList);
    }

    @ApiOperation("获取指标详情")
    @GetMapping("/getMetricsInfoById")
    public Result<MetricsInfoVo> getMetricsInfoById(@RequestParam Long id) {
        MetricsInfoVo metricsList = metricsService.getMetricsInfoById(id);
        return Result.success(metricsList);
    }

    @ApiOperation("保存用户自定义指标")
    @PostMapping("/saveUserMetric")
    public Result<String> saveUserMetric(SaveUserMetricPara para) {
        metricsService.saveUserMetric(para);
        return Result.success("保存成功");
    }

    @ApiOperation("删除用户自定义指标")
    @PostMapping("/deleteUserMetric")
    public Result<String> deleteUserMetric(DeleteUserMetricPara para) {
        metricsService.deleteUserMetric(para);
        return Result.success("保存成功");
    }

}
