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
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.SECTION_MISOPERATION;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.SECTION_OPERATION;

public class OperationDataCsvParser {

    private static final String CORRECT_MARKER = "TRUE";

    private static final String MISOPERATION_MARKER = "FALSE";

    private static final String OTHER_MARKER = "All";

    private static final String OPERATION_COMMAND_NAMES_RESOURCE = "/operation-command-names.properties";

    private static final String MISOPERATION_COMMAND_NAMES_RESOURCE = "/misoperation-command-names.properties";

    private static final Map<String, String> OPERATION_COMMAND_NAMES =
            loadCommandNames(OPERATION_COMMAND_NAMES_RESOURCE, false);

    private static final Map<String, String> MISOPERATION_COMMAND_NAMES =
            loadCommandNames(MISOPERATION_COMMAND_NAMES_RESOURCE, true);

    private OperationDataCsvParser() {
    }

    public static OperationDataReportVO parse(InputStream inputStream) throws IOException {
        return parse(inputStream, 1, 1, Integer.MAX_VALUE);
    }

    public static OperationDataReportVO parse(InputStream inputStream, int operationPageNum,
                                               int misoperationPageNum, int pageSize) throws IOException {
        OperationDataReportVO report = new OperationDataReportVO();
        report.setOperationPageNum(operationPageNum);
        report.setMisoperationPageNum(misoperationPageNum);
        report.setPageSize(pageSize);

        long operationFromIndex = (long) (operationPageNum - 1) * pageSize;
        long misoperationFromIndex = (long) (misoperationPageNum - 1) * pageSize;
        long operationToIndex = operationFromIndex + pageSize;
        long misoperationToIndex = misoperationFromIndex + pageSize;
        long operationCount = 0;
        long misoperationCount = 0;
        DataSection section = DataSection.MISOPERATION;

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
                    section = DataSection.OTHER;
                    continue;
                }
                if (StringUtils.equalsIgnoreCase(marker, OTHER_MARKER)) {
                    section = DataSection.OTHER;
                    continue;
                }

                if (section == DataSection.CORRECT) {
                    String operationType = resolveOperationType(firstColumn);
                    if (operationType == null) {
                        continue;
                    }
                    if (operationCount >= operationFromIndex && operationCount < operationToIndex) {
                        report.getOperationDataStatistics().add(
                                new OperationDataItemVO(operationType, record.get(1), record.get(2)));
                    }
                    operationCount++;
                } else if (section == DataSection.MISOPERATION) {
                    String operationType = resolveMisoperationType(firstColumn);
                    if (operationType == null) {
                        continue;
                    }
                    if (misoperationCount >= misoperationFromIndex && misoperationCount < misoperationToIndex) {
                        report.getMisoperationDataStatistics().add(
                                new OperationDataItemVO(operationType, record.get(1),
                                        calculateMisoperationScore(record.get(2))));
                    }
                    misoperationCount++;
                }
            }
        }
        report.setOperationDataTotal(operationCount);
        report.setMisoperationDataTotal(misoperationCount);
        return report;
    }

    /**
     * 流式解析 CSV 并按固定大小输出数据块，构建过程中最多保留两个数据块。
     */
    public static IndexSummary buildIndex(InputStream inputStream, int chunkSize,
                                           ChunkConsumer chunkConsumer) throws IOException {
        if (chunkSize < 1) {
            throw new IllegalArgumentException("数据块大小必须大于0");
        }

        List<OperationDataItemVO> operationChunk = new ArrayList<>(chunkSize);
        List<OperationDataItemVO> misoperationChunk = new ArrayList<>(chunkSize);
        int operationChunkNo = 0;
        int misoperationChunkNo = 0;
        long operationTotal = 0;
        long misoperationTotal = 0;
        DataSection section = DataSection.MISOPERATION;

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
                    section = DataSection.OTHER;
                    continue;
                }
                if (StringUtils.equalsIgnoreCase(marker, OTHER_MARKER)) {
                    section = DataSection.OTHER;
                    continue;
                }

                if (section == DataSection.CORRECT) {
                    String operationType = resolveOperationType(firstColumn);
                    if (operationType == null) {
                        continue;
                    }
                    OperationDataItemVO item = new OperationDataItemVO(
                            operationType, record.get(1), record.get(2));
                    operationChunk.add(item);
                    operationTotal++;
                    if (operationChunk.size() == chunkSize) {
                        chunkConsumer.accept(SECTION_OPERATION, operationChunkNo++,
                                new ArrayList<>(operationChunk));
                        operationChunk.clear();
                    }
                } else if (section == DataSection.MISOPERATION) {
                    String operationType = resolveMisoperationType(firstColumn);
                    if (operationType == null) {
                        continue;
                    }
                    OperationDataItemVO item = new OperationDataItemVO(
                            operationType, record.get(1), calculateMisoperationScore(record.get(2)));
                    misoperationChunk.add(item);
                    misoperationTotal++;
                    if (misoperationChunk.size() == chunkSize) {
                        chunkConsumer.accept(SECTION_MISOPERATION, misoperationChunkNo++,
                                new ArrayList<>(misoperationChunk));
                        misoperationChunk.clear();
                    }
                }
            }
        }

        if (!operationChunk.isEmpty()) {
            chunkConsumer.accept(SECTION_OPERATION, operationChunkNo, operationChunk);
        }
        if (!misoperationChunk.isEmpty()) {
            chunkConsumer.accept(SECTION_MISOPERATION, misoperationChunkNo, misoperationChunk);
        }
        return new IndexSummary(operationTotal, misoperationTotal);
    }

    private static String resolveOperationType(String operationType) {
        return OPERATION_COMMAND_NAMES.get(StringUtils.trim(operationType));
    }

    private static String resolveMisoperationType(String operationType) {
        String key = StringUtils.trim(operationType);
        return key == null ? null : MISOPERATION_COMMAND_NAMES.get(key.toLowerCase(Locale.ROOT));
    }

    private static String calculateMisoperationScore(String score) {
        BigDecimal originalScore = new BigDecimal(StringUtils.trim(score));
        if (BigDecimal.ZERO.compareTo(originalScore) == 0) {
            return "0";
        }
        return originalScore.subtract(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
    }

    private static Map<String, String> loadCommandNames(String resourcePath, boolean ignoreCase) {
        Properties properties = new Properties();
        try (InputStream inputStream = OperationDataCsvParser.class
                .getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalStateException("未找到指令名称映射文件：" + resourcePath);
            }
            properties.load(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }

        Map<String, String> commandNames = new HashMap<>();
        for (String key : properties.stringPropertyNames()) {
            String mapKey = ignoreCase ? key.toLowerCase(Locale.ROOT) : key;
            commandNames.put(mapKey, properties.getProperty(key));
        }
        return Collections.unmodifiableMap(commandNames);
    }

    @FunctionalInterface
    public interface ChunkConsumer {
        void accept(int sectionType, int chunkNo, List<OperationDataItemVO> data);
    }

    public static class IndexSummary {
        private final long operationTotal;
        private final long misoperationTotal;

        public IndexSummary(long operationTotal, long misoperationTotal) {
            this.operationTotal = operationTotal;
            this.misoperationTotal = misoperationTotal;
        }

        public long getOperationTotal() {
            return operationTotal;
        }

        public long getMisoperationTotal() {
            return misoperationTotal;
        }
    }

    private enum DataSection {
        CORRECT,
        MISOPERATION,
        OTHER
    }
}
