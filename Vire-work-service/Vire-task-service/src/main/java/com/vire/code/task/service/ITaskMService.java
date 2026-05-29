package com.vire.code.task.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.form.TaskMForm;
import com.vire.code.task.entity.dto.TaskMDeleteForm;
import com.vire.code.task.entity.form.ExperimentBatchQueryForm;
import com.vire.code.task.entity.form.SimpleSetTaskAddForm;
import com.vire.code.task.entity.form.TaskMessageForm;
import com.vire.code.task.entity.model.TaskM;
import com.vire.code.task.entity.vo.TaskMVo;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:54
 */
public interface ITaskMService extends IService<TaskM> {

    List<Long> runDesignTask(SimpleSetTaskAddForm simpleSetTaskAddForm);

    List<TaskMVo> experimentBatchList(ExperimentBatchQueryForm queryForm);

    void removeExperimentBatch(Long id);

    TaskM getTaskMDataByBatchId(String batchId);

    List<TaskMessageForm> getTaskMDataBySimpleSetId(Long simpleSetId);


    TaskMForm getTaskM(Long simpleSetId);

    void removeBatchExperimentBatch(TaskMDeleteForm taskMDeleteForm);
}
