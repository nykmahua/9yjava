package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.vo.OperationDataReportVO;

public interface IOperationDataReportService {

    OperationDataReportVO getOperationData(long replayId, int operationPageNum, int misoperationPageNum, int pageSize);

    void rebuildIndex(long replayId);
}
