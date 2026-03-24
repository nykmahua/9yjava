package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.service.IReviewReportService;
import com.vire.code.scenario.scenario.utils.ReviewReportGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.io.OutputStream;

@Slf4j
@Service
public class ReviewReportServiceImpl implements IReviewReportService {

    @Resource
    private IReplayRecordService replayRecordService;

    @Override
    public ReviewReportGenerator.ReviewReport generateReportData(long replayId) {
        InputStream is;
        try {
            is = replayRecordService.downloadEvtFile(replayId);
        } catch (Exception e) {
            log.info("获取evt文件失败，", e);
            return new ReviewReportGenerator.ReviewReport();
        }
        return ReviewReportGenerator.generateReportData(is);
    }

    @Override
    public void generateReport(long replayId, String reportName, String format, int type, OutputStream os) {
        InputStream is = null;
        try {
            is = replayRecordService.downloadEvtFile(replayId);
        } catch (Exception e) {
            log.info("获取evt文件失败，", e);
        }
        try {
            ReviewReportGenerator.generateReport(is, os, reportName, format, type);
        } catch (Exception e) {
            throw new ServiceException("复盘报告生成失败");
        }
    }

}
