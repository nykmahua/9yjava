package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ParameterVO;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentParamAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformComponentParamSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponentParam;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;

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
public interface IScenarioPlatformComponentParamService extends IService<ScenarioPlatformComponentParam> {


    /**
     * 保存平台组件属性信息
     * @param parameters 属性信息
     * @param componentId 组件 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     * @param platformId 平台 ID
     */
    void create(List<ParameterVO> parameters, Long componentId, Long scenarioId, Long versionId,Long platformId);

    /**
     * 查询列表
     * @param scenarioPlatformComponentSearchForm 查询条件
     * @return 平台参数列表
     */
    List<ScenarioPlatformComponentParamVO> selectList(ScenarioPlatformComponentParamSearchForm scenarioPlatformComponentSearchForm);

    /**
     * 查询平台组件参数 Map
     * @param componentIdList 组件 ID 集合
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @return 组件参数 Map
     */
    Map<Long, List<ScenarioPlatformComponentParamVO>> selectMapByScenarioIdAndPlatformIdAndComponentId(List<Long> componentIdList, Long scenarioId, Long platformId);


    /**
     * 查询平台组件参数 Map
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @return 组件参数 Map
     */
    Map<Long, Map<Long,List<ScenarioPlatformComponentParamVO>>> selectMapByScenarioIdAndPlatformId(Long scenarioId, List<Long> platformId);

    /**
     * 创建参数
     * @param scenarioPlatformComponentParamAddForm 保存参数
     */
    void create(ScenarioPlatformComponentParamAddForm scenarioPlatformComponentParamAddForm);

    /**
     * 查询平台组件参数
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @return 组件参数 Map; key:组件ID；value:组件参数
     */
    Map<Long, List<ScenarioPlatformComponentParam>> selectMapByScenarioIdAndPlatformId(Long scenarioId, Long platformId);

    /**
     * 删除组件参数信息
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @param componentId 组件 ID
     */
    void delete(Long scenarioId, Long platformId, Long componentId);
}