package com.vire.code.scenario.scenario.service.impl;

import com.vire.code.scenario.scenario.entity.model.OperationDataReportIndex;
import com.vire.code.scenario.scenario.mapper.OperationDataReportIndexMapper;
import com.vire.code.scenario.scenario.utils.OperationDataCsvParser;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.CHUNK_SIZE;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.STATUS_FAILED;
import static com.vire.code.scenario.scenario.consts.OperationDataReportIndexConstants.STATUS_READY;

@Service
public class OperationDataReportIndexCoordinator {

    private static final Logger log = LoggerFactory.getLogger(OperationDataReportIndexCoordinator.class);

    private static final int MAX_ERROR_MESSAGE_LENGTH = 2000;

    private static final long BUILD_STALE_MILLIS = 15 * 60 * 1000L;

    private final Set<Long> runningReplayIds = ConcurrentHashMap.newKeySet();

    @Resource
    private ThreadPoolTaskExecutor taskExecutor;

    @Resource
    private OperationDataReportIndexBuildService buildService;

    @Resource
    private OperationDataReportIndexMapper indexMapper;

    public boolean schedule(long indexId, long replayId, String sourceFingerprint) {
        if (!runningReplayIds.add(replayId)) {
            return false;
        }
        String buildToken = UUID.randomUUID().toString();
        Date now = new Date();
        try {
            int claimed = indexMapper.claimBuild(indexId, sourceFingerprint, buildToken,
                    now, new Date(now.getTime() - BUILD_STALE_MILLIS));
            if (claimed == 0) {
                runningReplayIds.remove(replayId);
                return false;
            }
            taskExecutor.execute(() -> build(indexId, replayId, sourceFingerprint, buildToken));
            return true;
        } catch (RuntimeException e) {
            runningReplayIds.remove(replayId);
            markFailed(indexId, sourceFingerprint, buildToken, "索引任务提交失败：" + e.getMessage());
            throw e;
        }
    }

    public boolean isRunning(long replayId) {
        return runningReplayIds.contains(replayId);
    }

    private void build(long indexId, long replayId, String sourceFingerprint, String buildToken) {
        try {
            OperationDataCsvParser.IndexSummary summary = buildService.rebuild(indexId, replayId, CHUNK_SIZE);
            OperationDataReportIndex index = getCurrentIndex(indexId, sourceFingerprint, buildToken);
            if (index == null) {
                return;
            }
            index.setStatus(STATUS_READY);
            index.setBuildToken(null);
            index.setOperationTotal(summary.getOperationTotal());
            index.setMisoperationTotal(summary.getMisoperationTotal());
            index.setErrorMessage(null);
            index.setUpdatedTime(new Date());
            indexMapper.updateById(index);
            log.info("操作数据报告索引构建完成, replayId:{}, operationTotal:{}, misoperationTotal:{}",
                    replayId, summary.getOperationTotal(), summary.getMisoperationTotal());
        } catch (Exception e) {
            log.error("操作数据报告索引构建失败, replayId:{}", replayId, e);
            markFailed(indexId, sourceFingerprint, buildToken, getErrorMessage(e));
        } finally {
            runningReplayIds.remove(replayId);
        }
    }

    private void markFailed(long indexId, String sourceFingerprint,
                            String buildToken, String errorMessage) {
        OperationDataReportIndex index = getCurrentIndex(indexId, sourceFingerprint, buildToken);
        if (index == null) {
            return;
        }
        index.setStatus(STATUS_FAILED);
        index.setBuildToken(null);
        index.setErrorMessage(StringUtils.left(errorMessage, MAX_ERROR_MESSAGE_LENGTH));
        index.setUpdatedTime(new Date());
        indexMapper.updateById(index);
    }

    private OperationDataReportIndex getCurrentIndex(long indexId, String sourceFingerprint,
                                                      String buildToken) {
        OperationDataReportIndex index = indexMapper.selectById(indexId);
        if (index == null
                || !StringUtils.equals(index.getSourceFingerprint(), sourceFingerprint)
                || !StringUtils.equals(index.getBuildToken(), buildToken)) {
            return null;
        }
        return index;
    }

    private String getErrorMessage(Exception e) {
        Throwable cause = e;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return StringUtils.defaultIfBlank(cause.getMessage(), cause.getClass().getSimpleName());
    }
}
