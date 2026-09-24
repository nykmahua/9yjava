package com.vire.code.task.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.task.entity.dto.ErrorLogRecord;
import com.vire.code.task.entity.form.ErrorLogQueryForm;
import com.vire.code.task.entity.model.ErrorLog;
import com.vire.code.task.entity.vo.ErrorLogListVo;
import com.vire.code.task.entity.vo.ErrorLogStatisticsVo;

public interface IErrorLogService extends IService<ErrorLog> {

    void record(ErrorLogRecord record);

    ErrorLogStatisticsVo statistics();

    ResultPage<ErrorLogListVo> list(ErrorLogQueryForm queryForm);
}
