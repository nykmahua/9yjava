package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignModifyRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskModifyRequest;
import com.vire.code.scenario.scenario.entity.model.ExperimentTask;
import com.vire.code.scenario.scenario.entity.vo.ExperimentTaskVo;

import java.util.List;

/**
 * <p>
 * 想定实验任务服务类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-01-20 10:59:18
 */
public interface IExperimentTaskService extends IService<ExperimentTask> {

    List<ExperimentTaskVo> getList();

    ExperimentTaskVo getById(Long id);

    Long create(ExperimentTaskCreateRequest request);

    Long createDesign(Long id, ExperimentTaskDesignCreateRequest request);

    void modify(Long id, ExperimentTaskModifyRequest request);

    void remove(Long id);

    void removeDesign(Long id);

    void run(Long id);

}