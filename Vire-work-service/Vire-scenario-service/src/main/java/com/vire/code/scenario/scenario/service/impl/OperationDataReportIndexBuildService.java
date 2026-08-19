package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.scenario.scenario.entity.model.OperationDataReportChunk;
import com.vire.code.scenario.scenario.mapper.OperationDataReportChunkMapper;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.utils.OperationDataCsvParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;

@Service
public class OperationDataReportIndexBuildService {

    @Resource
    private IReplayRecordService replayRecordService;

    @Resource
    private OperationDataReportChunkMapper chunkMapper;

    @Transactional(rollbackFor = Exception.class)
    public OperationDataCsvParser.IndexSummary rebuild(long indexId, long replayId, int chunkSize)
            throws IOException {
        chunkMapper.delete(Wrappers.<OperationDataReportChunk>lambdaQuery()
                .eq(OperationDataReportChunk::getIndexId, indexId));

        try (InputStream inputStream = replayRecordService.downloadOperationDataCsv(replayId)) {
            return OperationDataCsvParser.buildIndex(inputStream, chunkSize,
                    (sectionType, chunkNo, data) -> {
                        OperationDataReportChunk chunk = new OperationDataReportChunk();
                        chunk.setIndexId(indexId);
                        chunk.setSectionType(sectionType);
                        chunk.setChunkNo(chunkNo);
                        chunk.setRowCount(data.size());
                        chunk.setDataJson(JSON.toJSONString(data));
                        chunkMapper.insert(chunk);
                    });
        }
    }
}
