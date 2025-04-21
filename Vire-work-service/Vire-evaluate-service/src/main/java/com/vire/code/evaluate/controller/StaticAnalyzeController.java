package com.vire.code.evaluate.controller;

import cn.hutool.core.bean.BeanUtil;
import com.vire.code.evaluate.entity.vo.StaticAnalyzeResultVo;
import com.vire.code.evaluate.entity.model.StaticAnalyzeResult;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IStaticAnalyzeResultService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * 静态分析
 *
 * @author limeijin@vire.cn
 * @since 2024/8/8 16:04
 */

@Api(value = "静态分析", tags = "静态分析")
@RestController
@RequestMapping("/static-analyze")
public class StaticAnalyzeController {

    @Autowired
    private IStaticAnalyzeResultService analyzeService;

    @GetMapping("/getAnalyzeResult")
    @ApiOperation("进行静态分析")
    private Result<StaticAnalyzeResultVo> getAnalyzeResult(@RequestParam Long scenarioId,
                                                           @RequestParam(defaultValue = "100") Long rcs,
                                                           @RequestParam(defaultValue = "1") BigDecimal interval) {
        StaticAnalyzeResultVo result = analyzeService.analyzeAndSaveResult(scenarioId, rcs, interval);
        return Result.success(result);
    }


    @GetMapping("/getAnalyzeResultById")
    @ApiOperation("通过id查询分析记录")
    private Result<StaticAnalyzeResultVo> getAnalyzeResult(@RequestParam Integer id) {
        StaticAnalyzeResult result = analyzeService.getById(id);
        StaticAnalyzeResultVo vo = BeanUtil.copyProperties(result, StaticAnalyzeResultVo.class);
        return Result.success(vo);
    }


}
