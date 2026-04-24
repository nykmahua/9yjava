package com.vire.code.scenario.scenario.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.enums.experiment.ExperimentFactorMethod;
import com.vire.code.scenario.scenario.entity.vo.ExperimentFactorFullVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentParamListVo;

import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 9:08
 */
public interface IExperimentFactorService {
    /**
     * 添加因子到实验方案
     */
    void addFactorToDesign(AddExperimentFactorPara para);

    /**
     * 编辑因子
     */
    void editFactorToDesign(EditExperimentFactorPara para);

    /**
     * 根据设计方法及参数生成数据
     */
    double[] generateData(long factorId, ExperimentFactorMethod method, Map<String, Object> methodPara);

    /**
     * 设置因子设计方法及参数，生成数据
     */
    void setFactorsDesign(List<GenerateExperimentFactorDataPara> paras);

    /**
     * 获取实验方案的所有因子信息
     */
    List<ExperimentFactorFullVo> getDesignFactors(Long designId);

    /**
     * 获取实验方案的所有因子信息
     */
    List<ExperimentParamListVo> getParamListFromPlatform(String scenarioEditId, String startupFile, String platformName);

    JsonNode getMulitSampleScenarioParam(String scenarioEditId);

    List<ExperimentParamListVo> getMacroParamList(String scenarioEditId, String startupFile);

    /**
     * 删除因子
     */
    void deleteFactorFromDesign(List<Long> factorIds);

    List<TreeUtil.Node<Object>> getParamTree(String scenarioEditId);

    void addAllFactorInDesign(AddAllExperimentFactorPara para);

    void addAllFactorInDesignToLc(AddAllExperimentFactorParaToLc para);

    List<TreeUtil.Node<Object>> getParamTreeToLc();

    void updateFactorDesignByData(GenerateUpdateDataPara para);

    /**
     * 删除环境参数
     * @param id 实现设计 ID
     */
    void delete(Long id);
}
