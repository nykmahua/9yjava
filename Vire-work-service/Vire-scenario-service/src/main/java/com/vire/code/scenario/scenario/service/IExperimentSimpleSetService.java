package com.vire.code.scenario.scenario.service;

import com.vire.code.base.common.ResultPage;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.ExperimentSimpleSetVo;

import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 9:08
 */
public interface IExperimentSimpleSetService {
    /**
     * 方案id查询样本
     */
    ExperimentSimpleSetVo getSimpleSetByDesignId(Long designId);

    List<ExperimentSimpleSetVo> getSimpleSetInfoListByDesignId(Long designId);

    ResultPage<Map<String, Object>> getPagedSimpleSetById(Long simpleSetId, Long pageNo, Long size);

    /**
     * 创建样本集-大样本随机实验
     */
    ExperimentSimpleSetVo createSimpleSetRandomMultiSimple(SimpleSetRandomMultiSimplePara para);

    ExperimentSimpleSetVo getLatestSimpleSetByDesignId(Long designId);

    /**
     * 创建样本集全面设计
     */
    ExperimentSimpleSetVo createSimpleSetFullDesign(SimpleSetCreateFullDesignPara para);

    /**
     * 创建样本集自由设计
     */
    ExperimentSimpleSetVo createSimpleSetFreeDesign(SimpleSetCreateFreePara para);

    /**
     * 创建样本集-响应曲面设计
     */
    ExperimentSimpleSetVo createSimpleSetResponseSurface(SimpleSetResponseSurfacePara para);

    ExperimentSimpleSetVo createSimpleSetLatinHyperCubeDesign(SimpleSetCreateLatinHyperCubePara para);

    ExperimentSimpleSetVo createSimpleSetGridDesign(SimpleSetCreateGridPara para);

    ExperimentSimpleSetVo createSimpleSetRandomMultiSimpleNew(SimpleSetRandomMultiSimplePara para);

    void deleteDesign(Long simpleSetId, Integer index);

    void updateDesign(Long simpleSetId);

    void delete(Long designId);
}
