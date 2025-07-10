package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.utils.ReviewReportGenerator;

import java.io.OutputStream;

public interface IReviewReportService {

    ReviewReportGenerator.ReviewReport generateReportData(long replayId);

    void generateReport(long replayId, String reportName, String format, int type, OutputStream os);

}
