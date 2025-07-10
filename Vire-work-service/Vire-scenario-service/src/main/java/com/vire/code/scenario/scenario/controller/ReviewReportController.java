package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.service.IReviewReportService;
import com.vire.code.scenario.scenario.utils.ReviewReportGenerator;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.Pattern;
import java.io.IOException;
import java.net.URLEncoder;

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


    @ApiOperation(value = "生成复盘统计报告")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "replayId", value = "回放ID", required = true),
            @ApiImplicitParam(name = "reportName", value = "报告名称"),
            @ApiImplicitParam(name = "format", value = "报告格式(仅限docx与pdf)", allowableValues = "docx, pdf", required = true),
            @ApiImplicitParam(name = "preview", value = "是否为预览模式(仅pdf可用)"),
            @ApiImplicitParam(name = "type", value = "报告类型(1:交战报告，2:事件报告)", allowableValues = "1,2", required = true)
    })
    @PermitAll
    @GetMapping("/report")
    public void generateReport(@RequestParam @Valid Long replayId,
                               @RequestParam String reportName,
                               @RequestParam @Valid @Pattern(regexp = "docx|pdf") String format,
                               @RequestParam boolean preview,
                               @RequestParam int type, HttpServletResponse response) throws IOException {

        if (preview && !StringUtils.equalsIgnoreCase(format, "pdf")) {
            throw new ServiceException("仅支持预览 pdf 格式");
        }

        try (ServletOutputStream os = response.getOutputStream()) {
            reviewReportService.generateReport(replayId, reportName, format, type, os);

            if (preview && StringUtils.equalsIgnoreCase(format, "pdf")) {
                response.setContentType("application/octet-stream");
                response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(reportName + "." + format, "UTF-8"));
                response.setCharacterEncoding("utf-8");
            } else {
                response.setContentType("application/pdf");
            }
        }
    }

}
