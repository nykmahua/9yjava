package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogDeleteRequest;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogEditRequest;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogSaveRequest;
import com.vire.code.scenario.scenario.entity.form.WorkoutLogSearchRequest;
import com.vire.code.scenario.scenario.entity.model.WorkoutLog;
import com.vire.code.scenario.scenario.entity.vo.WorkoutLogInfoVO;
import com.vire.code.scenario.scenario.entity.vo.WorkoutLogVO;
import com.vire.code.base.feign.entity.form.EvaluationReplayImportRequest;

import java.util.List;

/**
 * <p>
 * 训练记录服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-18 15:57:59
 */
public interface IWorkoutLogService extends IService<WorkoutLog> {

    Page<WorkoutLogVO> selectPage(Page<WorkoutLog> page,WorkoutLogSearchRequest searchRequest);

    List<WorkoutLogVO> list(WorkoutLogSearchRequest searchRequest);

    List<WorkoutLog> listByUniqueIds(List<String> uniqueIds);

    WorkoutLogInfoVO getInfo(Long id);

    Long create(WorkoutLogSaveRequest request);

    void update(WorkoutLogEditRequest request);

    void delete(Long id);

    void deleteBatch(WorkoutLogDeleteRequest request);

    Long importEvaluationReplay(EvaluationReplayImportRequest request, Long userId);

    void deleteEvaluationReplay(Long replayId);

}
