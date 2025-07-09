package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.utils.ReviewReportGenerator;

public interface IReviewReportService {

    ReviewReportGenerator.ReviewReport generateReportData(long replayId);

}
