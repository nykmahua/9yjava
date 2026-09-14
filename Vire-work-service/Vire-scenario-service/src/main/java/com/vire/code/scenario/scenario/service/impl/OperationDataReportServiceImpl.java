package com.vire.code.scenario.scenario.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.OperationDataReportChunk;
import com.vire.code.scenario.scenario.entity.model.OperationDataReportIndex;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.entity.vo.OperationDataItemVO;
import com.vire.code.scenario.scenario.entity.vo.OperationDataReportVO;
import com.vire.code.scenario.scenario.mapper.OperationDataReportChunkMapper;
import com.vire.code.scenario.scenario.mapper.OperationDataReportIndexMapper;
import com.vire.code.scenario.scenario.service.IOperationDataReportService;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.CHUNK_SIZE;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.SECTION_MISOPERATION;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.SECTION_OPERATION;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.STATUS_BUILDING;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.STATUS_READY;

@Service
public class OperationDataReportServiceImpl implements IOperationDataReportService {

    private static final int MAX_PAGE_SIZE = 1000;

    private static final String OPERATION_DATA_CSV_PREFIX = "ZRAutoFlightCMDEvent_";

    /** 修改指令映射或索引排序规则时同步升级该版本，使已有索引自动失效并重建。 */
    private static final String OPERATION_DATA_MAPPING_VERSION = "operation-command-name-v6";

    private final Map<Long, Object> replayLocks = new ConcurrentHashMap<>();

    @Resource
    private IReplayRecordService replayRecordService;

    @Resource
    private OperationDataReportIndexMapper indexMapper;

    @Resource
    private OperationDataReportChunkMapper chunkMapper;

    @Resource
    private OperationDataReportIndexCoordinator indexCoordinator;

    @Override
    public OperationDataReportVO getOperationData(long replayId, int operationPageNum,
                                                    int misoperationPageNum, int pageSize) {
        validatePage(operationPageNum, misoperationPageNum, pageSize);
        OperationDataReportVO report = createReport(operationPageNum, misoperationPageNum, pageSize);
        ReplayRecord replayRecord = getReplayRecord(replayId);
        String sourceFingerprint = buildSourceFingerprint(replayRecord);
        OperationDataReportIndex index = getIndex(replayId);

        if (index == null || !StringUtils.equals(index.getSourceFingerprint(), sourceFingerprint)) {
            index = prepareIndex(replayRecord, sourceFingerprint, false);
        } else if (STATUS_BUILDING.equals(index.getStatus()) && !indexCoordinator.isRunning(replayId)) {
            indexCoordinator.schedule(index.getId(), replayId, sourceFingerprint);
        }

        report.setIndexStatus(index.getStatus());
        report.setIndexError(index.getErrorMessage());
        report.setOperationDataTotal(defaultLong(index.getOperationTotal()));
        report.setMisoperationDataTotal(defaultLong(index.getMisoperationTotal()));
        if (!STATUS_READY.equals(index.getStatus())) {
            return report;
        }

        report.setOperationDataStatistics(loadPage(index.getId(), SECTION_OPERATION,
                operationPageNum, pageSize, report.getOperationDataTotal()));
        report.setMisoperationDataStatistics(loadPage(index.getId(), SECTION_MISOPERATION,
                misoperationPageNum, pageSize, report.getMisoperationDataTotal()));
        return report;
    }

    @Override
    public void rebuildIndex(long replayId) {
        ReplayRecord replayRecord = getReplayRecord(replayId);
        prepareIndex(replayRecord, buildSourceFingerprint(replayRecord), true);
    }

    private OperationDataReportIndex prepareIndex(ReplayRecord replayRecord,
                                                   String sourceFingerprint, boolean force) {
        long replayId = replayRecord.getId();
        synchronized (replayLocks.computeIfAbsent(replayId, key -> new Object())) {
            OperationDataReportIndex index = getIndex(replayId);
            if (!force && index != null
                    && StringUtils.equals(index.getSourceFingerprint(), sourceFingerprint)) {
                if (STATUS_BUILDING.equals(index.getStatus())) {
                    indexCoordinator.schedule(index.getId(), replayId, sourceFingerprint);
                }
                return index;
            }

            Date now = new Date();
            if (index == null) {
                index = new OperationDataReportIndex();
                index.setReplayId(replayId);
                index.setCreatedTime(now);
            }
            index.setSourceFingerprint(sourceFingerprint);
            index.setStatus(STATUS_BUILDING);
            index.setBuildToken(null);
            index.setOperationTotal(0L);
            index.setMisoperationTotal(0L);
            index.setErrorMessage(null);
            index.setUpdatedTime(now);
            if (index.getId() == null) {
                try {
                    indexMapper.insert(index);
                } catch (DuplicateKeyException e) {
                    OperationDataReportIndex concurrentIndex = getIndex(replayId);
                    if (concurrentIndex == null) {
                        throw e;
                    }
                    index = concurrentIndex;
                    if (!force && StringUtils.equals(index.getSourceFingerprint(), sourceFingerprint)) {
                        indexCoordinator.schedule(index.getId(), replayId, sourceFingerprint);
                        return index;
                    }
                    index.setSourceFingerprint(sourceFingerprint);
                    index.setStatus(STATUS_BUILDING);
                    index.setBuildToken(null);
                    index.setOperationTotal(0L);
                    index.setMisoperationTotal(0L);
                    index.setErrorMessage(null);
                    index.setUpdatedTime(now);
                    indexMapper.updateById(index);
                }
            } else {
                indexMapper.updateById(index);
            }
            indexCoordinator.schedule(index.getId(), replayId, sourceFingerprint);
            return index;
        }
    }

    private List<OperationDataItemVO> loadPage(long indexId, int sectionType,
                                                int pageNum, int pageSize, long total) {
        long fromIndex = (long) (pageNum - 1) * pageSize;
        if (fromIndex >= total) {
            return new ArrayList<>();
        }
        long toIndex = Math.min(fromIndex + pageSize, total);
        int firstChunkNo = (int) (fromIndex / CHUNK_SIZE);
        int lastChunkNo = (int) ((toIndex - 1) / CHUNK_SIZE);

        List<OperationDataReportChunk> chunks = chunkMapper.selectList(
                Wrappers.<OperationDataReportChunk>lambdaQuery()
                        .eq(OperationDataReportChunk::getIndexId, indexId)
                        .eq(OperationDataReportChunk::getSectionType, sectionType)
                        .between(OperationDataReportChunk::getChunkNo, firstChunkNo, lastChunkNo)
                        .orderByAsc(OperationDataReportChunk::getChunkNo));
        Map<Integer, OperationDataReportChunk> chunkMap = chunks.stream().collect(Collectors.toMap(
                OperationDataReportChunk::getChunkNo, chunk -> chunk));

        List<OperationDataItemVO> page = new ArrayList<>(pageSize);
        for (int chunkNo = firstChunkNo; chunkNo <= lastChunkNo; chunkNo++) {
            OperationDataReportChunk chunk = chunkMap.get(chunkNo);
            if (chunk == null) {
                throw new ServiceException("操作数据报告索引不完整，请重新构建索引");
            }
            List<OperationDataItemVO> data = JSON.parseArray(chunk.getDataJson(), OperationDataItemVO.class);
            long chunkFromIndex = (long) chunkNo * CHUNK_SIZE;
            int start = (int) Math.max(0, fromIndex - chunkFromIndex);
            int end = (int) Math.min(data.size(), toIndex - chunkFromIndex);
            if (start < end) {
                page.addAll(data.subList(start, end));
            }
        }
        return page;
    }

    private OperationDataReportIndex getIndex(long replayId) {
        return indexMapper.selectOne(Wrappers.<OperationDataReportIndex>lambdaQuery()
                .eq(OperationDataReportIndex::getReplayId, replayId));
    }

    private ReplayRecord getReplayRecord(long replayId) {
        ReplayRecord replayRecord = replayRecordService.getById(replayId);
        if (replayRecord == null) {
            throw new ServiceException("回放记录不存在");
        }
        return replayRecord;
    }

    private String buildSourceFingerprint(ReplayRecord replayRecord) {
        StringBuilder source = new StringBuilder();
        source.append(replayRecord.getId()).append('|')
                .append(StringUtils.defaultString(replayRecord.getFileList())).append('|')
                .append(StringUtils.defaultString(replayRecord.getLocalOutputDir())).append('|')
                .append(replayRecord.getUpdatedTime() == null ? 0 : replayRecord.getUpdatedTime().getTime())
                .append('|').append(OPERATION_DATA_MAPPING_VERSION);
        appendLocalFileVersion(replayRecord.getLocalOutputDir(), source);
        return UUID.nameUUIDFromBytes(source.toString().getBytes(StandardCharsets.UTF_8)).toString();
    }

    private void appendLocalFileVersion(String localOutputDir, StringBuilder source) {
        if (StringUtils.isBlank(localOutputDir)) {
            return;
        }
        File outputDir = new File(localOutputDir);
        File[] csvFiles = outputDir.listFiles(file -> file.isFile() && isOperationDataCsv(file.getName()));
        if (csvFiles == null || csvFiles.length == 0) {
            return;
        }
        File csvFile = java.util.Arrays.stream(csvFiles)
                .max(Comparator.comparingLong(File::lastModified))
                .orElse(null);
        if (csvFile != null) {
            source.append('|').append(csvFile.getAbsolutePath())
                    .append('|').append(csvFile.length())
                    .append('|').append(csvFile.lastModified());
        }
    }

    private boolean isOperationDataCsv(String fileName) {
        String lowerCaseName = StringUtils.defaultString(fileName).toLowerCase(Locale.ROOT);
        return lowerCaseName.startsWith(OPERATION_DATA_CSV_PREFIX.toLowerCase(Locale.ROOT))
                && lowerCaseName.endsWith(".csv");
    }

    private OperationDataReportVO createReport(int operationPageNum,
                                                 int misoperationPageNum, int pageSize) {
        OperationDataReportVO report = new OperationDataReportVO();
        report.setOperationPageNum(operationPageNum);
        report.setMisoperationPageNum(misoperationPageNum);
        report.setPageSize(pageSize);
        return report;
    }

    private void validatePage(int operationPageNum, int misoperationPageNum, int pageSize) {
        if (operationPageNum < 1 || misoperationPageNum < 1) {
            throw new ServiceException("页码必须大于0");
        }
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new ServiceException("每页条数必须在1到1000之间");
        }
    }

    private long defaultLong(Long value) {
        return value == null ? 0 : value;
    }
}
