package com.vire.code.scenario.scenario.event;

import com.vire.code.scenario.scenario.service.IOperationDataReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class OperationDataReportIndexEventListener {

    private static final Logger log = LoggerFactory.getLogger(OperationDataReportIndexEventListener.class);

    @Resource
    private IOperationDataReportService operationDataReportService;

    @EventListener
    public void rebuildIndex(OperationDataCsvChangedEvent event) {
        try {
            operationDataReportService.rebuildIndex(event.getReplayId());
        } catch (Exception e) {
            log.error("提交操作数据报告索引任务失败, replayId:{}", event.getReplayId(), e);
        }
    }
}
