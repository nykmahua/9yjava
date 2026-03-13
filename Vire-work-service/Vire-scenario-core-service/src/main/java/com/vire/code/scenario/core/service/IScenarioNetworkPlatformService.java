package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformDeleteRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkPlatformSearchRequest;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioNetworkPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkPlatformInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkPlatformVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 想定网络平台设备表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 10:42:20
 */
public interface IScenarioNetworkPlatformService extends IService<ScenarioNetworkPlatform> {

    /**
     * 获取网络平台设备数据
     * @param searchRequest 查询条件
     * @return 网络平台设备数据
     */
    List<ScenarioNetworkPlatformVO> list(ScenarioNetworkPlatformSearchRequest searchRequest);

    /**
     * 获取网络平台设备详情
     * @param id ID
     * @return 网络平台设备数据
     */
    ScenarioNetworkPlatformInfoVO getInfo(Long id);

    /**
     * 新增网络平台设备
     * @param request 新增数据
     * @return ID
     */
    Long create(ScenarioNetworkPlatformSaveRequest request);

    /**
     * 修改网络平台设备
     * @param request 修改数据
     */
    void update(ScenarioNetworkPlatformEditRequest request);

    /**
     * 删除网络平台设备
     * @param id ID
     */
    void delete(Long id);

    /**
     * 批量删除网络平台设备
     * @param request 删除数据
     */
    void deleteBatch(ScenarioNetworkPlatformDeleteRequest request);

    /**
     * 根据想定 ID 查询网络平台设备
     * @param scenarioId 想定 ID
     * @return 网络平台设备 key:网络 ID; value:网络平台设备
     */
    Map<Long,List<ScenarioNetworkPlatform>> selectMapByScenarioId(Long scenarioId);

    /**
     * 根据想定 ID 查询网络平台设备
     * @param scenarioId 想定 ID
     * @return 网络平台设备
     */
    List<ScenarioNetworkPlatform> selectListByScenarioId(Long scenarioId);

    /**
     * 保存网络配置信息
     * @param networkCommList 网络信息
     * @param networkId 网络 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void saveNetworkPlatform(List<GenerateScenarioSaveRequest.NetworkCommModel> networkCommList, Map<String, ScenarioPlatform> platformMap, Map<Long, List<ScenarioPlatformComponent>> platformComponentMap, Long networkId, Long scenarioId, Long versionId);
}
