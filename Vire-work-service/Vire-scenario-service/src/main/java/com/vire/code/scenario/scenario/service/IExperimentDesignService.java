package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ExperimentDesign;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignBatchVoToLc;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignVo;
import com.vire.code.scenario.scenario.entity.vo.ExperimentDesignVoToLc;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/5 16:43
 */
public interface IExperimentDesignService {

    /**
     * 查询想定的方案列表
     *
     * @param scenarioId  想定id
     * @param startupFile 启动文件
     * @param searchKey   搜索关键字
     */
    List<ExperimentDesignVo> list(long scenarioId, String startupFile, String searchKey);

    ExperimentDesign addDesign(AddExperimentDesignPara para);

    /**
     * 删除设计方案
     */
    void delDesignById(long designId);

    void editDesign(EditExperimentDesignPara para);

    void copyDesign(CopyExperimentDesignPara para);

    //---LC---
    ExperimentDesign addDesignToLc(AddExperimentDesignParaToLc para);

    void editDesignToLc(EditExperimentDesignParaToLc para);

    void copyDesignToLc(CopyExperimentDesignParaToLc para);

    List<ExperimentDesignVoToLc> listToLc(Long scenarioId, String searchKey);

    void editDesignBatchToLc(EditExperimentDesignBatchParaToLc para);

    void addDesignBatchToLc(EditExperimentDesignBatchParaToLc para);

    List<ExperimentDesignBatchVoToLc> listBatchToLc(Long scenarioId, String searchKey);
}
