package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.environment.EnvironmentEditForm;
import com.vire.code.scenario.core.entity.model.scenario.Environmental;
import com.vire.code.scenario.core.entity.vo.scenario.environment.EnvironmentParamVO;

import javax.validation.Valid;

/**
 * <p>
 * 想定环境模型表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:55:54
 */
public interface IEnvironmentalService extends IService<Environmental> {


    /**
     * 保存环境配置参数
     * @param req 请求参数
     */
    void saveEnvironment(EnvironmentEditForm req);

    /**
     * 获取环境数据
     * @param scenarioId 想定ID
     * @return
     */
    EnvironmentParamVO getEnvironmental(Long scenarioId);

    /**
     * 获取环境数据
     * @param scenarioId 想定ID
     * @return
     */
    Environmental getEnvironmentalByScenarioId(Long scenarioId);
}