package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.utils.UserDataAccessUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.ReplayDurationSaveForm;
import com.vire.code.scenario.scenario.entity.model.ReplayRecord;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;

@Service
@RequiredArgsConstructor
public class ReplayDurationService {
    private final JdbcTemplate jdbcTemplate;
    private final IReplayRecordService replayRecordService;

    public void save(ReplayDurationSaveForm form) {
        Long userId = UserDataAccessUtil.currentUserId();
        Long scenarioId = form.getScenarioId();
        String clientId = form.getClientId();
        Double planned = form.getPlannedSeconds();
        Double actual = form.getActualSeconds();
        if ((planned != null && !Double.isFinite(planned)) || (actual != null && !Double.isFinite(actual))) {
            throw new ServiceException("仿真时长格式不正确");
        }
        if (planned == null && actual == null) {
            return;
        }
        int finalTime = actual != null && form.isFinalTime() ? 1 : 0;
        try {
            jdbcTemplate.update("INSERT INTO SXD_REPLAY_DURATION "
                            + "(USER_ID, SOURCE_ID, CLIENT_ID, PLANNED_SECONDS, ACTUAL_SECONDS, FINAL_TIME) "
                            + "VALUES (?, ?, ?, ?, ?, ?)", userId, scenarioId, clientId, planned, actual, finalTime);
            return;
        } catch (DataIntegrityViolationException e) {
            // 停止请求和结束消息可能同时上报同一轮仿真，合并到已有记录。
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM SXD_REPLAY_DURATION "
                            + "WHERE USER_ID = ? AND SOURCE_ID = ? AND CLIENT_ID = ?",
                    Integer.class, userId, scenarioId, clientId);
            if (count == null || count == 0) {
                throw e;
            }
        }
        if (planned != null) {
            jdbcTemplate.update("UPDATE SXD_REPLAY_DURATION SET PLANNED_SECONDS = ? "
                            + "WHERE USER_ID = ? AND SOURCE_ID = ? AND CLIENT_ID = ? AND PLANNED_SECONDS IS NULL",
                    planned, userId, scenarioId, clientId);
        }
        if (actual != null) {
            // 结束消息中的时间优先于最后一次收到的运行时间。
            jdbcTemplate.update("UPDATE SXD_REPLAY_DURATION SET ACTUAL_SECONDS = ?, FINAL_TIME = ? "
                            + "WHERE USER_ID = ? AND SOURCE_ID = ? AND CLIENT_ID = ? "
                            + "AND (ACTUAL_SECONDS IS NULL OR (FINAL_TIME = 0 AND (? = 1 OR ACTUAL_SECONDS < ?)))",
                    actual, finalTime, userId, scenarioId, clientId, finalTime, actual);
        }
    }

    public Duration findByReplayId(Long replayId) {
        Long userId = UserDataAccessUtil.currentUserId();
        ReplayRecord replay = replayRecordService.getOne(Wrappers.<ReplayRecord>lambdaQuery()
                .eq(ReplayRecord::getId, replayId)
                .eq(ReplayRecord::getUserId, userId)
                .eq(ReplayRecord::getIsDelete, 0));
        if (replay == null || replay.getSourceId() == null || replay.getUniqueId() == null) {
            return null;
        }
        return jdbcTemplate.query("SELECT PLANNED_SECONDS, ACTUAL_SECONDS FROM SXD_REPLAY_DURATION "
                        + "WHERE USER_ID = ? AND SOURCE_ID = ? AND CLIENT_ID = ?",
                (rs, row) -> new Duration(readSeconds(rs, 1), readSeconds(rs, 2)),
                userId, replay.getSourceId(), replay.getUniqueId()).stream().findFirst().orElse(null);
    }

    private Double readSeconds(ResultSet rs, int column) throws SQLException {
        double seconds = rs.getDouble(column);
        return rs.wasNull() ? null : seconds;
    }

    @Getter
    @AllArgsConstructor
    public static class Duration {
        private final Double plannedSeconds;
        private final Double actualSeconds;
    }
}
