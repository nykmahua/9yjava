package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.vire.code.scenario.scenario.entity.model.OperationDataReportChunk;
import com.vire.code.scenario.scenario.entity.model.OperationDataReportIndex;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.entity.vo.OperationDataItemVO;
import com.vire.code.scenario.scenario.entity.vo.OperationDataReportVO;
import com.vire.code.scenario.scenario.mapper.OperationDataReportChunkMapper;
import com.vire.code.scenario.scenario.mapper.OperationDataReportIndexMapper;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.apache.ibatis.builder.MapperBuilderAssistant;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.SECTION_MISOPERATION;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.SECTION_OPERATION;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.STATUS_BUILDING;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.STATUS_READY;

@ExtendWith(MockitoExtension.class)
class OperationDataReportServiceImplTest {

    @BeforeAll
    static void initializeTableInfo() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""),
                OperationDataReportIndex.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""),
                OperationDataReportChunk.class);
    }

    @InjectMocks
    private OperationDataReportServiceImpl service;

    @Mock
    private IReplayRecordService replayRecordService;

    @Mock
    private OperationDataReportIndexMapper indexMapper;

    @Mock
    private OperationDataReportChunkMapper chunkMapper;

    @Mock
    private OperationDataReportIndexCoordinator indexCoordinator;

    @Test
    void firstRequestShouldReturnBuildingWithoutReadingCsv() throws Exception {
        ReplayRecord replayRecord = replayRecord(7L, "files");
        Mockito.when(replayRecordService.getById(7L)).thenReturn(replayRecord);
        Mockito.doAnswer(invocation -> {
            OperationDataReportIndex index = invocation.getArgument(0);
            index.setId(11L);
            return 1;
        }).when(indexMapper).insert(Mockito.any(OperationDataReportIndex.class));
        Mockito.when(indexCoordinator.schedule(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyString()))
                .thenReturn(true);

        OperationDataReportVO report = service.getOperationData(7L, 1, 1, 100);

        Assertions.assertEquals(STATUS_BUILDING, report.getIndexStatus());
        Assertions.assertTrue(report.getOperationDataStatistics().isEmpty());
        Mockito.verify(replayRecordService, Mockito.never()).downloadOperationDataCsv(Mockito.anyLong());
    }

    @Test
    void readyIndexShouldReadOnlyRequiredChunks() {
        ReplayRecord replayRecord = replayRecord(7L, "files");
        Mockito.when(replayRecordService.getById(7L)).thenReturn(replayRecord);

        OperationDataReportIndex index = new OperationDataReportIndex();
        index.setId(11L);
        index.setReplayId(7L);
        index.setSourceFingerprint(fingerprint("7|files||0|operation-command-name-v5"));
        index.setStatus(STATUS_READY);
        index.setOperationTotal(4L);
        index.setMisoperationTotal(2L);
        Mockito.when(indexMapper.selectOne(Mockito.any())).thenReturn(index);

        OperationDataReportChunk operationChunk = chunk(11L, SECTION_OPERATION,
                new OperationDataItemVO("A", "1", "10"),
                new OperationDataItemVO("B", "2", "20"),
                new OperationDataItemVO("C", "3", "30"),
                new OperationDataItemVO("D", "4", "40"));
        OperationDataReportChunk misoperationChunk = chunk(11L, SECTION_MISOPERATION,
                new OperationDataItemVO("X", "5", "-10"),
                new OperationDataItemVO("Y", "6", "-20"));
        Mockito.when(chunkMapper.selectList(Mockito.any()))
                .thenReturn(Collections.singletonList(operationChunk),
                        Collections.singletonList(misoperationChunk));

        OperationDataReportVO report = service.getOperationData(7L, 2, 1, 2);

        Assertions.assertEquals(STATUS_READY, report.getIndexStatus());
        Assertions.assertEquals(4, report.getOperationDataTotal());
        Assertions.assertEquals("C", report.getOperationDataStatistics().get(0).getOperationType());
        Assertions.assertEquals("D", report.getOperationDataStatistics().get(1).getOperationType());
        Assertions.assertEquals("X", report.getMisoperationDataStatistics().get(0).getOperationType());
        Mockito.verify(chunkMapper, Mockito.times(2)).selectList(Mockito.any());
        Mockito.verify(replayRecordService, Mockito.never()).downloadOperationDataCsv(Mockito.anyLong());
    }

    private ReplayRecord replayRecord(long id, String fileList) {
        ReplayRecord replayRecord = new ReplayRecord();
        replayRecord.setId(id);
        replayRecord.setFileList(fileList);
        return replayRecord;
    }

    private OperationDataReportChunk chunk(long indexId, int sectionType,
                                            OperationDataItemVO... data) {
        OperationDataReportChunk chunk = new OperationDataReportChunk();
        chunk.setIndexId(indexId);
        chunk.setSectionType(sectionType);
        chunk.setChunkNo(0);
        chunk.setRowCount(data.length);
        chunk.setDataJson(JSON.toJSONString(Arrays.asList(data)));
        return chunk;
    }

    private String fingerprint(String source) {
        return UUID.nameUUIDFromBytes(source.getBytes(StandardCharsets.UTF_8)).toString();
    }
}
