package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.vo.OperationDataReportVO;
import com.vire.code.scenario.scenario.service.IOperationDataReportService;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.utils.OperationDataCsvParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;

@Service
public class OperationDataReportServiceImpl implements IOperationDataReportService {

    private static final Logger log = LoggerFactory.getLogger(OperationDataReportServiceImpl.class);

    @Resource
    private IReplayRecordService replayRecordService;

    @Override
    public OperationDataReportVO getOperationData(long replayId) {
        try (InputStream inputStream = replayRecordService.downloadOperationDataCsv(replayId)) {
            return OperationDataCsvParser.parse(inputStream);
        } catch (IOException e) {
            log.error("解析指令操作数据CSV文件失败, replayId:{}", replayId, e);
            throw new ServiceException("解析指令操作数据CSV文件失败");
        }
    }
}
