package com.vire.code.scenario.scenario.utils;

import com.alibaba.fastjson.JSON;
import com.vire.code.scenario.scenario.entity.vo.OperationDataItemVO;
import com.vire.code.scenario.scenario.entity.vo.OperationDataReportVO;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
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

    private static final Comparator<OperationDataItemVO> OPERATION_TIME_COMPARATOR =
            (left, right) -> compareOperationTime(
                    left.getOperationTime(), right.getOperationTime());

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
     * 流式解析 CSV，将数据按操作时间升序排序后，以固定大小的数据块输出。
     */
    public static IndexSummary buildIndex(InputStream inputStream, int chunkSize,
                                           ChunkConsumer chunkConsumer) throws IOException {
        if (chunkSize < 1) {
            throw new IllegalArgumentException("数据块大小必须大于0");
        }

        List<OperationDataItemVO> operationChunk = new ArrayList<>(chunkSize);
        List<OperationDataItemVO> misoperationChunk = new ArrayList<>(chunkSize);
        List<Path> operationRuns = new ArrayList<>();
        List<Path> misoperationRuns = new ArrayList<>();
        long operationTotal = 0;
        long misoperationTotal = 0;
        DataSection section = DataSection.MISOPERATION;
        Path tempDirectory = Files.createTempDirectory("operation-data-sort-");

        try {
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
                        operationChunk.add(new OperationDataItemVO(
                                operationType, record.get(1), record.get(2)));
                        operationTotal++;
                        if (operationChunk.size() == chunkSize) {
                            operationRuns.add(writeSortedRun(
                                    tempDirectory, "operation-", operationChunk));
                            operationChunk.clear();
                        }
                    } else if (section == DataSection.MISOPERATION) {
                        String operationType = resolveMisoperationType(firstColumn);
                        if (operationType == null) {
                            continue;
                        }
                        misoperationChunk.add(new OperationDataItemVO(
                                operationType, record.get(1),
                                calculateMisoperationScore(record.get(2))));
                        misoperationTotal++;
                        if (misoperationChunk.size() == chunkSize) {
                            misoperationRuns.add(writeSortedRun(
                                    tempDirectory, "misoperation-", misoperationChunk));
                            misoperationChunk.clear();
                        }
                    }
                }
            }

            if (!operationChunk.isEmpty()) {
                operationRuns.add(writeSortedRun(tempDirectory, "operation-", operationChunk));
            }
            if (!misoperationChunk.isEmpty()) {
                misoperationRuns.add(writeSortedRun(
                        tempDirectory, "misoperation-", misoperationChunk));
            }

            mergeSortedRuns(operationRuns, SECTION_OPERATION, chunkSize, chunkConsumer);
            mergeSortedRuns(misoperationRuns, SECTION_MISOPERATION, chunkSize, chunkConsumer);
            return new IndexSummary(operationTotal, misoperationTotal);
        } finally {
            deleteTempFiles(tempDirectory, operationRuns, misoperationRuns);
        }
    }

    private static Path writeSortedRun(Path tempDirectory, String prefix,
                                       List<OperationDataItemVO> data) throws IOException {
        data.sort(OPERATION_TIME_COMPARATOR);
        Path runFile = Files.createTempFile(tempDirectory, prefix, ".jsonl");
        boolean writeSucceeded = false;
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(runFile, StandardCharsets.UTF_8)) {
                for (OperationDataItemVO item : data) {
                    writer.write(JSON.toJSONString(item));
                    writer.newLine();
                }
            }
            writeSucceeded = true;
            return runFile;
        } finally {
            if (!writeSucceeded) {
                deleteTempFile(runFile);
            }
        }
    }

    private static void mergeSortedRuns(List<Path> runFiles, int sectionType, int chunkSize,
                                        ChunkConsumer chunkConsumer) throws IOException {
        Comparator<RunCursor> cursorComparator = (left, right) -> {
            int timeComparison = OPERATION_TIME_COMPARATOR.compare(
                    left.getCurrent(), right.getCurrent());
            return timeComparison != 0
                    ? timeComparison : Integer.compare(left.getRunNo(), right.getRunNo());
        };
        PriorityQueue<RunCursor> queue = new PriorityQueue<>(cursorComparator);
        List<RunCursor> cursors = new ArrayList<>(runFiles.size());
        List<OperationDataItemVO> outputChunk = new ArrayList<>(chunkSize);
        int outputChunkNo = 0;

        try {
            for (int runNo = 0; runNo < runFiles.size(); runNo++) {
                RunCursor cursor = new RunCursor(runNo, runFiles.get(runNo));
                cursors.add(cursor);
                if (cursor.moveNext()) {
                    queue.offer(cursor);
                }
            }

            while (!queue.isEmpty()) {
                RunCursor cursor = queue.poll();
                outputChunk.add(cursor.getCurrent());
                if (outputChunk.size() == chunkSize) {
                    chunkConsumer.accept(sectionType, outputChunkNo++,
                            new ArrayList<>(outputChunk));
                    outputChunk.clear();
                }
                if (cursor.moveNext()) {
                    queue.offer(cursor);
                }
            }

            if (!outputChunk.isEmpty()) {
                chunkConsumer.accept(sectionType, outputChunkNo, outputChunk);
            }
        } finally {
            for (RunCursor cursor : cursors) {
                cursor.close();
            }
        }
    }

    private static int compareOperationTime(String left, String right) {
        BigDecimal leftTime = parseOperationTime(left);
        BigDecimal rightTime = parseOperationTime(right);
        if (leftTime == null) {
            return rightTime == null ? 0 : 1;
        }
        if (rightTime == null) {
            return -1;
        }
        return leftTime.compareTo(rightTime);
    }

    private static BigDecimal parseOperationTime(String operationTime) {
        try {
            return new BigDecimal(StringUtils.trim(operationTime));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void deleteTempFiles(Path tempDirectory, List<Path> operationRuns,
                                        List<Path> misoperationRuns) {
        List<Path> runFiles = new ArrayList<>(operationRuns.size() + misoperationRuns.size());
        runFiles.addAll(operationRuns);
        runFiles.addAll(misoperationRuns);
        for (Path runFile : runFiles) {
            deleteTempFile(runFile);
        }
        deleteTempFile(tempDirectory);
    }

    private static void deleteTempFile(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            path.toFile().deleteOnExit();
        }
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

    private static class RunCursor implements Closeable {

        private final int runNo;
        private final BufferedReader reader;
        private OperationDataItemVO current;

        RunCursor(int runNo, Path runFile) throws IOException {
            this.runNo = runNo;
            this.reader = Files.newBufferedReader(runFile, StandardCharsets.UTF_8);
        }

        boolean moveNext() throws IOException {
            String line = reader.readLine();
            current = line == null ? null : JSON.parseObject(line, OperationDataItemVO.class);
            return current != null;
        }

        int getRunNo() {
            return runNo;
        }

        OperationDataItemVO getCurrent() {
            return current;
        }

        @Override
        public void close() throws IOException {
            reader.close();
        }
    }

    private enum DataSection {
        CORRECT,
        MISOPERATION,
        OTHER
    }
}
