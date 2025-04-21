package com.vire.code.evaluate.controller;

import com.vire.code.evaluate.entity.vo.EvaluationRecordVo;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IEvaluationRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 指标体系计算结果 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@RestController
@Api(tags = "指标体系计算结果管理接口", value = "指标体系计算结果管理接口")
@RequestMapping("/evaluation-record")
public class EvaluationRecordController {

    @Autowired
    private IEvaluationRecordService recordService;

    @GetMapping("/listAll")
    @ApiOperation("查询指标体系评估结果")
    public Result<List<EvaluationRecordVo>> listAll(@RequestParam(required = false) String key) {
        return Result.success(recordService.listAll(key));
    }

}
