package com.vire.code.scenario.scenario.utils;

import com.vire.code.scenario.scenario.entity.vo.OperationDataItemVO;
import com.vire.code.scenario.scenario.entity.vo.OperationDataReportVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.SECTION_MISOPERATION;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.SECTION_OPERATION;

class OperationDataCsvParserTest {

    @Test
    void parseOperationData() throws Exception {
        String csv = "dataItemName,time,value\n"
                + "RangingScore,0,85\n"
                + "TRUE,TRUE,TRUE\n"
                + "1,73.820158,0\n"
                + "98,76.183794,3\n"
                + "164,81.274704,0\n"
                + "165,81.274704,0\n"
                + "FSS_STATE_OUT,82.274704,0\n"
                + "FALSE,FALSE,FALSE\n"
                + "2,81.274704,-15\n"
                + "All,All,All\n"
                + "3,88.660539,100\n"
                + "FlyContral,88.660539,92.5\n";

        OperationDataReportVO report = OperationDataCsvParser.parse(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));

        List<OperationDataItemVO> operationData = report.getOperationDataStatistics();
        Assertions.assertEquals(5, operationData.size());
        Assertions.assertEquals(5, report.getOperationDataTotal());
        Assertions.assertEquals("上舵", operationData.get(0).getOperationType());
        Assertions.assertEquals("73.820158", operationData.get(0).getOperationTime());
        Assertions.assertEquals("0", operationData.get(0).getScore());
        Assertions.assertEquals("空指令", operationData.get(1).getOperationType());
        Assertions.assertEquals("带宽选择", operationData.get(2).getOperationType());
        Assertions.assertEquals("3", operationData.get(3).getOperationType());
        Assertions.assertEquals("FlyContral", operationData.get(4).getOperationType());
        Assertions.assertEquals("92.5", operationData.get(4).getScore());

        List<OperationDataItemVO> misoperationData = report.getMisoperationDataStatistics();
        Assertions.assertEquals(1, misoperationData.size());
        Assertions.assertEquals("2", misoperationData.get(0).getOperationType());
        Assertions.assertEquals("81.274704", misoperationData.get(0).getOperationTime());
        Assertions.assertEquals("-15", misoperationData.get(0).getScore());
    }

    @Test
    void parseOperationDataByPage() throws Exception {
        String csv = "dataItemName,time,value\n"
                + "TRUE,TRUE,TRUE\n"
                + "1,1,10\n"
                + "2,2,20\n"
                + "3,3,30\n"
                + "FALSE,FALSE,FALSE\n"
                + "D,4,-10\n"
                + "E,5,-20\n"
                + "All,All,All\n"
                + "F,6,60\n";

        OperationDataReportVO report = OperationDataCsvParser.parse(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)), 2, 1, 2);

        Assertions.assertEquals(4, report.getOperationDataTotal());
        Assertions.assertEquals(2, report.getMisoperationDataTotal());
        Assertions.assertEquals(2, report.getOperationPageNum());
        Assertions.assertEquals(1, report.getMisoperationPageNum());
        Assertions.assertEquals(2, report.getPageSize());
        Assertions.assertEquals(2, report.getOperationDataStatistics().size());
        Assertions.assertEquals("降高", report.getOperationDataStatistics().get(0).getOperationType());
        Assertions.assertEquals("F", report.getOperationDataStatistics().get(1).getOperationType());
        Assertions.assertEquals(2, report.getMisoperationDataStatistics().size());
    }

    @Test
    void buildIndexByChunk() throws Exception {
        String csv = "dataItemName,time,value\n"
                + "TRUE,TRUE,TRUE\n"
                + "69,1,10\n"
                + "70,2,20\n"
                + "FSS_STATE_OUT,2.5,0\n"
                + "71,3,30\n"
                + "165,3.5,0\n"
                + "FALSE,FALSE,FALSE\n"
                + "D,4,-10\n"
                + "E,5,-20\n"
                + "All,All,All\n"
                + "F,6,60\n";
        Map<Integer, List<List<OperationDataItemVO>>> chunks = new HashMap<>();

        OperationDataCsvParser.IndexSummary summary = OperationDataCsvParser.buildIndex(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)), 2,
                (sectionType, chunkNo, data) -> chunks
                        .computeIfAbsent(sectionType, key -> new ArrayList<>())
                        .add(data));

        Assertions.assertEquals(4, summary.getOperationTotal());
        Assertions.assertEquals(2, summary.getMisoperationTotal());
        Assertions.assertEquals(2, chunks.get(SECTION_OPERATION).size());
        Assertions.assertEquals("火控开", chunks.get(SECTION_OPERATION).get(0).get(0).getOperationType());
        Assertions.assertEquals("载荷关", chunks.get(SECTION_OPERATION).get(0).get(1).getOperationType());
        Assertions.assertEquals("载荷开", chunks.get(SECTION_OPERATION).get(1).get(0).getOperationType());
        Assertions.assertEquals("F", chunks.get(SECTION_OPERATION).get(1).get(1).getOperationType());
        Assertions.assertEquals(1, chunks.get(SECTION_MISOPERATION).size());
        Assertions.assertEquals("E", chunks.get(SECTION_MISOPERATION).get(0).get(1).getOperationType());
    }
}
