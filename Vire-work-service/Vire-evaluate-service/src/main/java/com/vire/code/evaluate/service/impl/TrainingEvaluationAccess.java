package com.vire.code.evaluate.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.utils.UserDataAccessUtil;
import com.vire.code.evaluate.entity.model.EvaluationRecord;
import com.vire.code.evaluate.entity.model.IndicatorSystemTask;
import com.vire.code.evaluate.mapper.EvaluationRecordMapper;
import com.vire.code.evaluate.mapper.IndicatorSystemTaskMapper;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TrainingEvaluationAccess {

    private final IndicatorSystemTaskMapper taskMapper;
    private final EvaluationRecordMapper recordMapper;

    public TrainingEvaluationAccess(IndicatorSystemTaskMapper taskMapper, EvaluationRecordMapper recordMapper) {
        this.taskMapper = taskMapper;
        this.recordMapper = recordMapper;
    }

    public void requireConfigAccess(Integer configId) {
        if (configId == null) return;
        Long userId = UserDataAccessUtil.currentUserId();
        if (taskMapper.selectCount(Wrappers.<IndicatorSystemTask>lambdaQuery()
                .eq(IndicatorSystemTask::getInfoId, configId)
                .and(query -> query.ne(IndicatorSystemTask::getUserId, userId)
                        .or().isNull(IndicatorSystemTask::getUserId))) > 0) {
            throw new ServiceException("无权访问其他用户的评估任务");
        }
    }

    public void requireResultAccess(Integer recordId) {
        EvaluationRecord record = recordMapper.selectById(recordId);
        if (record != null) {
            requireConfigAccess(record.getConfigId());
        }
    }

    // 只限制关联教员训练评估任务的配置，保留常规效能评估配置的访问方式。
    public Set<Integer> otherTeachersConfigIds() {
        Long userId = UserDataAccessUtil.currentUserId();
        return taskMapper.selectList(Wrappers.<IndicatorSystemTask>lambdaQuery()
                .select(IndicatorSystemTask::getInfoId)
                .isNotNull(IndicatorSystemTask::getInfoId)
                .and(query -> query.ne(IndicatorSystemTask::getUserId, userId)
                        .or().isNull(IndicatorSystemTask::getUserId)))
                .stream().map(IndicatorSystemTask::getInfoId).collect(Collectors.toSet());
    }
}
