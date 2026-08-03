package com.vire.code.evaluate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskSearchRequest;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskSaveRequest;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskEditRequest;
import com.vire.code.evaluate.entity.form.IndicatorSystemTaskDeleteRequest;
import com.vire.code.evaluate.entity.model.IndicatorSystemTask;
import com.vire.code.evaluate.entity.vo.IndicatorSystemTaskVO;
import com.vire.code.evaluate.entity.vo.IndicatorSystemTaskInfoVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * <p>
 * 教员评估任务表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-07-23 17:48:45
 */
public interface IIndicatorSystemTaskService extends IService<IndicatorSystemTask> {

    Page<IndicatorSystemTaskVO> selectPage(Page<IndicatorSystemTask> page,IndicatorSystemTaskSearchRequest searchRequest);

    List<IndicatorSystemTaskVO> list(IndicatorSystemTaskSearchRequest searchRequest);

    IndicatorSystemTaskInfoVO getInfo(Long id);

    Long create(IndicatorSystemTaskSaveRequest request);

    void update(IndicatorSystemTaskEditRequest request);

    void delete(Long id);

    void deleteBatch(IndicatorSystemTaskDeleteRequest request);

    void deleteByRecordIds(List<Long> recordIds);

    void runEvaluate(Integer taskId);
}
