package com.vire.code.task.controller;

import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.task.entity.form.ErrorLogQueryForm;
import com.vire.code.task.entity.model.ErrorLog;
import com.vire.code.task.entity.vo.ErrorLogListVo;
import com.vire.code.task.entity.vo.ErrorLogStatisticsVo;
import com.vire.code.task.service.IErrorLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/error-log")
@Api(value = "报错日志", tags = "报错日志")
public class ErrorLogController {

    @Autowired
    private IErrorLogService errorLogService;

    @GetMapping("/statistics")
    @ApiOperation("报错日志统计")
    public Result<ErrorLogStatisticsVo> statistics() {
        return Result.success(errorLogService.statistics());
    }

    @PostMapping("/list")
    @ApiOperation("报错日志分页列表")
    public Result<ResultPage<ErrorLogListVo>> list(@RequestBody @Validated ErrorLogQueryForm queryForm) {
        return Result.success(errorLogService.list(queryForm));
    }

    @GetMapping("/{id}")
    @ApiOperation("报错日志详情")
    public Result<ErrorLog> detail(@PathVariable Long id) {
        ErrorLog errorLog = errorLogService.getById(id);
        if (errorLog == null) {
            throw new ServiceException("报错日志不存在");
        }
        return Result.success(errorLog);
    }
}
