package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainAddForm;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChain;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.vo.scenario.chain.ScenarioCommandChainListVO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * <p>
 * 指挥链表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 15:01:36
 */
public interface IScenarioCommandChainService extends IService<ScenarioCommandChain> {


    /**
     * 修改指挥链
     * @param para 修改参数
     */
    void editChainCommand(ScenarioCommandChainEditForm para);

    /**
     * 获取指挥链数据
     * @param scenarioId 想定 ID
     * @return 指挥链ListVO
     */
    List<ScenarioCommandChainListVO> selectChainCommandByScenarioId(Long scenarioId);

    /**
     * 根据想定 ID 查询指挥链数据
     * @param scenarioId 想定 ID
     * @return 指挥链实体集合
     */
    List<ScenarioCommandChain> selectListByScenarioId(Long scenarioId);

    /**
     * 删除指挥链
     * @param scenarioCommandChainDeleteForm 删除条件
     */
    void delete(ScenarioCommandChainDeleteForm scenarioCommandChainDeleteForm);

    /**
     * 保存指挥链
     * @param scenarioCommandChainAddForm 指挥链数据
     */
    void save(ScenarioCommandChainAddForm scenarioCommandChainAddForm);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId);

    /**
     * 查询指挥链数据
     * @param scenarioId 想定 ID
     * @param commandChainId 指挥链 ID
     * @return 指挥链 Map
     */
    Map<Long, ScenarioCommandChain> selectMapByScenarioAndCommandChainId(Long scenarioId, Collection<Long> commandChainId);

    /**
     * 保存指挥链
     * @param commandChainList 指挥链信息
     * @param platformMap 平台 MAP
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void saveCommandChain(List<GenerateScenarioSaveRequest.CommandChainModel> commandChainList, Map<String, ScenarioPlatform> platformMap, Long scenarioId, Long versionId);

    /**
     * 查询指挥链信息
     * @param scenarioId 想定 ID
     * @return Map key:指挥链名称
     */
    Map<String, ScenarioCommandChain> selectMapByScenario(Long scenarioId);
}
