package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigDeleteRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigEditRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.network.ScenarioNetworkConfigSearchRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioNetworkConfig;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkConfigInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.network.ScenarioNetworkConfigVO;

import java.util.List;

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

}
