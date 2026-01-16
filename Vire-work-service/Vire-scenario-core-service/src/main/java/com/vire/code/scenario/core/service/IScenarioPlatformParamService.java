package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ParameterVO;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamEditForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformParamSearchForm;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformParamVO;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 平台参数表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-06 10:25:08
 */
public interface IScenarioPlatformParamService extends IService<ScenarioPlatformParam> {


    /**
     * 保存平台参数列表
     * @param parameters 参数
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void saveBatch(List<ParameterVO> parameters,Long platformId,Long scenarioId,Long versionId);

    /**
     * 查询平台参数列表
     * @param scenarioPlatformParamSearchForm 查询条件
     * @return 平台参数列表
     */
    List<ScenarioPlatformParamVO> selectList(ScenarioPlatformParamSearchForm scenarioPlatformParamSearchForm);

    /**
     * 查询平台参数 Map
     * @param scenarioId 想定 ID
     * @param platformIdList 平台 ID 集合
     * @param isEdit 是否编辑过
     * @return 平台参数 Map
     */
    Map<Long, List<ScenarioPlatformParamVO>> selectMapByScenarioIdAndPlatformId(Long scenarioId, List<Long> platformIdList,String isEdit);

    /**
     * 保存平台参数
     * @param scenarioPlatformParamAddForm 平台参数
     */
    void create(ScenarioPlatformParamAddForm scenarioPlatformParamAddForm);

    /**
     *
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     * @param oldPlatformId 旧平台 ID
     * @param newPlatformId 新平台 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId, Long oldPlatformId, Long newPlatformId);
}