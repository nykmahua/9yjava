package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.service.IReviewReportService;
import com.vire.code.scenario.scenario.utils.ReviewReportGenerator;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.io.OutputStream;

@Service
public class ReviewReportServiceImpl implements IReviewReportService {

    @Resource
    private IReplayRecordService replayRecordService;

    @Override
    public ReviewReportGenerator.ReviewReport generateReportData(long replayId) {
        InputStream is = replayRecordService.downloadEvtFile(replayId);
        return ReviewReportGenerator.generateReportData(is);
    }

    @Override
    public void generateReport(long replayId, String reportName, String format, int type, OutputStream os) {
        InputStream is = replayRecordService.downloadEvtFile(replayId);
        try {
            ReviewReportGenerator.generateReport(is, os, reportName, format, type);
        } catch (Exception e) {
            throw new ServiceException("复盘报告生成失败");
        }
    }

}
