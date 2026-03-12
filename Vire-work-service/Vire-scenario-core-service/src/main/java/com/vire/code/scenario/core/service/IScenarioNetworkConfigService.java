package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigDeleteRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigSearchRequest;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioNetworkConfig;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkConfigInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkConfigVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 想定网络配置表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 10:42:19
 */
public interface IScenarioNetworkConfigService extends IService<ScenarioNetworkConfig> {

    /**
     * 获取网络配置列表
     * @param searchRequest 查询条件
     * @return 网络配置列表数据
     */
    List<ScenarioNetworkConfigVO> list(ScenarioNetworkConfigSearchRequest searchRequest);

    /**
     * 获取网络配置详情
     * @param id ID
     * @return 网络配置详情
     */
    ScenarioNetworkConfigInfoVO getInfo(Long id);

    /**
     * 创建网络配置
     * @param request 创建数据
     * @return ID
     */
    Long create(ScenarioNetworkConfigSaveRequest request);

    /**
     * 修改网络配置
     * @param request 修改数据
     */
    void update(ScenarioNetworkConfigEditRequest request);

    /**
     * 删除网络配置
     * @param id ID
     */
    void delete(Long id);

    /**
     * 批量删除网络配置
     * @param request 删除数据
     */
    void deleteBatch(ScenarioNetworkConfigDeleteRequest request);

    /**
     * 查询网络配置数据
     * @param scenarioId 想定 ID
     * @param networkConfigId 网络配置 ID
     * @return 网络配置 ID
     */
    Map<Long, ScenarioNetworkConfig> selectMapByScenarioIdAndNetworkConfigId(Long scenarioId, Collection<Long> networkConfigId);

    /**
     * 查询网络配置集合
     * @param scenarioId 想定 ID
     * @return 网络配置集合
     */
    List<ScenarioNetworkConfig> selectListByScenarioId(Long scenarioId);

    /**
     * 根据想定 ID 查询网络配置
     * @param scenarioId 想定 ID
     * @return 网络配置
     */
    Map<Long, Map<Long, String>> selectMapByScenarioId(Long scenarioId);

    /**
     * 保存网络
     * @param networkCommList 网络信息
     * @param platformMap 平台 Map
     * @param platformComponentMap 平台组件 Map
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void saveNetwork(List<GenerateScenarioSaveRequest.NetworkModel> networkCommList, Map<String, ScenarioPlatform> platformMap, Map<Long, List<ScenarioPlatformComponent>> platformComponentMap, Long scenarioId, Long versionId);
}
