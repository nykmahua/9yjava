package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.ExperimentMonteCaloSaveRequest;
import com.vire.code.scenario.scenario.entity.model.ExperimentMonteCalo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentMonteCaloInfoVO;

/**
 * <p>
 * 实验设计蒙特卡洛参数服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-28 10:21:06
 */
public interface IExperimentMonteCaloService extends IService<ExperimentMonteCalo> {

    /**
     * 获取蒙特卡洛参数详情
     * @param designId 实验 ID
     * @param scenarioId 想定 ID
     * @return 蒙特卡洛参数详情
     */
    ExperimentMonteCaloInfoVO getInfo(Long designId,Long scenarioId);

    /**
     * 新增蒙特卡洛参数
     * @param request 新增数据
     */
    void saveOrUpdate(ExperimentMonteCaloSaveRequest request);
}
