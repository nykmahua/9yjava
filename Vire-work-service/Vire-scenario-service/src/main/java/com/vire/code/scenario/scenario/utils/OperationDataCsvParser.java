package com.vire.code.scenario.scenario.utils;

import com.vire.code.scenario.scenario.entity.vo.OperationDataItemVO;
import com.vire.code.scenario.scenario.entity.vo.OperationDataReportVO;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class OperationDataCsvParser {

    private static final String CORRECT_MARKER = "TRUE";

    private static final String MISOPERATION_MARKER = "FALSE";

    private static final String OTHER_MARKER = "All";

    private OperationDataCsvParser() {
    }

    public static OperationDataReportVO parse(InputStream inputStream) throws IOException {
        OperationDataReportVO report = new OperationDataReportVO();
        DataSection section = DataSection.NONE;

        try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT)) {
            for (CSVRecord record : parser) {
                if (record.size() < 3) {
                    continue;
                }

                String firstColumn = record.get(0);
                String marker = StringUtils.trim(firstColumn);
                if (StringUtils.equalsIgnoreCase(marker, CORRECT_MARKER)) {
                    section = DataSection.CORRECT;
                    continue;
                }
                if (StringUtils.equalsIgnoreCase(marker, MISOPERATION_MARKER)) {
                    section = DataSection.MISOPERATION;
                    continue;
                }
                if (StringUtils.equalsIgnoreCase(marker, OTHER_MARKER)) {
                    section = DataSection.OTHER;
                    continue;
                }

                OperationDataItemVO item = new OperationDataItemVO(firstColumn, record.get(1), record.get(2));
                if (section == DataSection.CORRECT || section == DataSection.OTHER) {
                    report.getOperationDataStatistics().add(item);
                } else if (section == DataSection.MISOPERATION) {
                    report.getMisoperationDataStatistics().add(item);
                }
            }
        }
        return report;
    }

    private enum DataSection {
        NONE,
        CORRECT,
        MISOPERATION,
        OTHER
    }
}
