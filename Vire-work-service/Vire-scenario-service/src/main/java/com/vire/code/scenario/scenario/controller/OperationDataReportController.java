package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.vo.OperationDataReportVO;
import com.vire.code.scenario.scenario.service.IOperationDataReportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@Api(tags = "复盘统计", value = "复盘统计")
@RequestMapping("/review-report")
public class OperationDataReportController {

    @Resource
    private IOperationDataReportService operationDataReportService;

    @ApiOperation(value = "获取操作数据统计")
    @GetMapping("/operation-data")
    public Result<OperationDataReportVO> getOperationData(@RequestParam("replayId") Long replayId,
                                                           @RequestParam(value = "operationPageNum", defaultValue = "1") Integer operationPageNum,
                                                           @RequestParam(value = "misoperationPageNum", defaultValue = "1") Integer misoperationPageNum,
                                                           @RequestParam(value = "pageSize", defaultValue = "100") Integer pageSize) {
        return Result.success(operationDataReportService.getOperationData(
                replayId, operationPageNum, misoperationPageNum, pageSize));
    }

    @ApiOperation(value = "重新构建操作数据报告索引")
    @PostMapping("/operation-data/index/rebuild")
    public Result<Void> rebuildOperationDataIndex(@RequestParam("replayId") Long replayId) {
        operationDataReportService.rebuildIndex(replayId);
        return Result.success();
    }
}
