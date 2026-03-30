package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ExperimentTaskDesignModifyRequest;
import com.vire.code.scenario.scenario.entity.model.ExperimentTaskDesign;
import com.vire.code.scenario.scenario.entity.vo.ExperimentTaskDesignVo;

import java.util.List;

/**
 * <p>
 * 想定实验任务-设计服务类
 * </p>
 *
 * @author hfs@vire.cn
 * @date 2026-03-30 14:38:50
 */
public interface IExperimentTaskDesignService extends IService<ExperimentTaskDesign> {

    List<ExperimentTaskDesignVo> getList();

    ExperimentTaskDesignVo getById(Long id);

    Long create(ExperimentTaskDesignCreateRequest request);

    void modify(Long id, ExperimentTaskDesignModifyRequest request);

    void remove(Long id);

}