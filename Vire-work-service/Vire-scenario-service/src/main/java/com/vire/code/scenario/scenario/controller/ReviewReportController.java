package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.service.IReviewReportService;
import com.vire.code.scenario.scenario.utils.ReviewReportGenerator;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@Api(tags = "复盘统计", value = "复盘统计")
@RequestMapping("/review-report")
public class ReviewReportController {

    @Resource
    private IReviewReportService reviewReportService;

    @ApiOperation(value = "获取复盘统计数据")
    @GetMapping("/data")
    public Result<ReviewReportGenerator.ReviewReport> generateReportData(@RequestParam Long replayId) {
        ReviewReportGenerator.ReviewReport report = reviewReportService.generateReportData(replayId);
        return Result.success(report);
    }

}
