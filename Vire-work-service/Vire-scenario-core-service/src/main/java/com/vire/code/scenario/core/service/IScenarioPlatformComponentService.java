package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.scenario.core.entity.form.scenario.platform.*;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.vo.scenario.component.ScenarioPlatformComponentParamVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentVO;
import com.vire.code.scenario.core.feign.vo.PlatformTypeInfoVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 想定平台组件服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-18 10:37:25
 */
public interface IScenarioPlatformComponentService extends IService<ScenarioPlatformComponent> {

    /**
     * 添加平台组件
     * @param para 数据
     */
    Long addPlatformComponent(ScenarioPlatformComponentAddForm para);

    /**
     * 根据想定 ID 查询所有组件
     * @param scenarioId 想定 ID
     * @return
     */
    Map<Long, List<ScenarioPlatformComponent>> selectMapByScenarioId(Long scenarioId);

    /**
     * 根据组件名称和平台 ID 获取平台组件
     * @param componentName 组件名称
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @return
     */
    ScenarioPlatformComponent getByPlatformComponentNameAndPlatformIdAndScenarioId(String componentName, Long platformId, Long scenarioId);

    /**
     * 编辑平台组件
     * @param platformComponentEditForm 数据
     */
    void editPlatformComponent(ScenarioPlatformComponentEditForm platformComponentEditForm);

    /**
     * 查询平台组件信息以及其他
     * @param platformComponentSearchForm 查询数据
     * @return
     */
    ScenarioPlatformComponentInfoVO selectPlatformComponentList(ScenarioPlatformComponentParamSearchForm platformComponentSearchForm);

    /**
     * 查询平台组件列表
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @return
     */
    List<ScenarioPlatformComponent> selectPlatformComponentListByPlatformIdAndScenarioId(Long platformId, Long scenarioId);

    /**
     * 删除平台组件
     * @param scenarioPlatformComponentDeleteForm 删除条件数据
     */
    void deletePlatformComponent(ScenarioPlatformComponentDeleteForm scenarioPlatformComponentDeleteForm);

    /**
     * 校验是否存在移动组件
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     */
    void validateExistMover(Long scenarioId, Long platformId);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     * @param platformId 平台 ID
     * @param newPlatformId 新平台 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId, Long platformId, Long newPlatformId);

    /**
     * 保存平台
     * @param components 平台信息
     */
    void create(List<PlatformTypeInfoVO.ComponentInfo> components,Long platformId,Long scenarioId,Long versionId);

    /**
     * 查询组件参数列表
     * @param platformComponentList 平台组件列表
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @return 组件参数 Map
     */
    Map<Long, List<ScenarioPlatformComponentParamVO>> selectPlatformComponentParamMap(List<ScenarioPlatformComponent> platformComponentList, Long scenarioId, Long platformId);

    /**
     * 创建平台
     * @param scenarioPlatformIdList 平台 ID 集合
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void createDefaultMover(List<Long> scenarioPlatformIdList,Long scenarioId,Long versionId);

    /**
     * 查询平台组件，只查询设备
     * @param scenarioId 想定 ID
     * @param platformIdList 平台 ID
     * @return 平台组件
     */
    Map<Long, List<ScenarioPlatformComponent>> selectMapOnlyCommByScenarioIdAndPlatformId(Long scenarioId, List<Long> platformIdList);

    /**
     * 查询平台通信设备信息
     * @param platformComponentSearchForm 查询条件
     * @return 平台通信设备信息
     */
    List<ScenarioPlatformComponentVO> getPlatformComm(ScenarioPlatformComponentSearchForm platformComponentSearchForm);

    /**
     * 查询组件信息 Map
     * @param scenarioId 想定 ID
     * @param componentIdCollection 组件 ID
     * @return
     */
    Map<Long, ScenarioPlatformComponent> selectMapByScenarioAndComponentId(Long scenarioId, Collection<Long> componentIdCollection);

    /**
     * 保存平台组件
     * @param platformComponentList 平台组件集合
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void savePlatformComponent(boolean existMover,List<GenerateScenarioSaveRequest.PlatformComponentModel> platformComponentList, Map<String, ModelVO.PlatformTypeComponent> componentMap, Long platformId, Long scenarioId, Long versionId);

    /**
     * 查询平台组件信息
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @return 平台组件信息 key:组件名称
     */
    Map<String, ScenarioPlatformComponent> selectMapByScenarioIdAndPlatformId(Long scenarioId, Long platformId);
}
