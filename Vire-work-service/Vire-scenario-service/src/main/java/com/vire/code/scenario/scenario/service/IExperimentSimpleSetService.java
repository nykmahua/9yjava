package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.vo.ExperimentSimpleSetVo;
import com.vire.code.scenario.scenario.entity.form.SimpleSetCreateFreePara;
import com.vire.code.scenario.scenario.entity.form.SimpleSetCreateFullDesignPara;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 9:08
 */
public interface IExperimentSimpleSetService {
    /**
     * 方案id查询样本
     */
    ExperimentSimpleSetVo getSimpleSetByDesignId(Long designId);

    /**
     * 创建样本集全面设计
     */
    ExperimentSimpleSetVo createSimpleSetFullDesign(SimpleSetCreateFullDesignPara para);

    /**
     * 创建样本集自由设计
     */
    ExperimentSimpleSetVo createSimpleSetFreeDesign(SimpleSetCreateFreePara para);
}
