package com.vire.code.task.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.task.entity.form.TaskQueryForm;
import com.vire.code.base.entity.form.TaskResultNotifyForm;
import com.vire.code.task.entity.model.Task;
import com.vire.code.task.entity.vo.TaskVo;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:50
 */
public interface ITaskService extends IService<Task> {

    ResultPage<TaskVo> list(TaskQueryForm queryForm);

    void deleteBatch(List<Long> ids);

    void notify(TaskResultNotifyForm notifyForm);

    void pause(Long id);

    void resume(Long id);

    void terminate(Long id);

    void reset(Long id);

    void setClockRate(Long id, Double rate);

    void removeHeartBeatTimeoutTask(Long time);

    void removeProcessTimeoutTask(Long time);

    void dispatchTask();
}
