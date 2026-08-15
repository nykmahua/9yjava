package com.vire.code.scenario.scenario.utils;

import com.vire.code.scenario.scenario.entity.vo.OperationDataItemVO;
import com.vire.code.scenario.scenario.entity.vo.OperationDataReportVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

class OperationDataCsvParserTest {

    @Test
    void parseOperationData() throws Exception {
        String csv = "dataItemName,time,value\n"
                + "RangingScore,0,85\n"
                + "TRUE,TRUE,TRUE\n"
                + "FSS_AUTOFLIGHT_CMD,73.820158,0\n"
                + "FSS_CMD_OUT,76.183794,3\n"
                + "LV_LOAD_DATA,81.274704,0\n"
                + "LV_LOAD_DATA,81.274704,0\n"
                + "FALSE,FALSE,FALSE\n"
                + "LV_LOAD_DATA,81.274704,-15\n"
                + "All,All,All\n"
                + "FlyContral,88.660539,100\n"
                + "ZaiHeContral,88.660539,92.5\n";

        OperationDataReportVO report = OperationDataCsvParser.parse(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));

        List<OperationDataItemVO> operationData = report.getOperationDataStatistics();
        Assertions.assertEquals(6, operationData.size());
        Assertions.assertEquals("FSS_AUTOFLIGHT_CMD", operationData.get(0).getOperationType());
        Assertions.assertEquals("73.820158", operationData.get(0).getOperationTime());
        Assertions.assertEquals("0", operationData.get(0).getScore());
        Assertions.assertEquals("ZaiHeContral", operationData.get(5).getOperationType());
        Assertions.assertEquals("92.5", operationData.get(5).getScore());

        List<OperationDataItemVO> misoperationData = report.getMisoperationDataStatistics();
        Assertions.assertEquals(1, misoperationData.size());
        Assertions.assertEquals("LV_LOAD_DATA", misoperationData.get(0).getOperationType());
        Assertions.assertEquals("81.274704", misoperationData.get(0).getOperationTime());
        Assertions.assertEquals("-15", misoperationData.get(0).getScore());
    }
}
