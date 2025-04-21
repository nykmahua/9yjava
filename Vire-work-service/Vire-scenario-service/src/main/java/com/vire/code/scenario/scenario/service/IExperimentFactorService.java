package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.form.AddExperimentFactorPara;
import com.vire.code.scenario.scenario.entity.form.EditExperimentFactorPara;
import com.vire.code.scenario.scenario.entity.form.GenerateExperimentFactorDataPara;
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
    List<Double> generateData(long factorId,String method, Map<String, Object> methodPara);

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

    List<ExperimentParamListVo> getMacroParamList(String scenarioEditId, String startupFile);

    /**
     * 删除因子
     */
    void deleteFactorFromDesign(Long factorId);
}
