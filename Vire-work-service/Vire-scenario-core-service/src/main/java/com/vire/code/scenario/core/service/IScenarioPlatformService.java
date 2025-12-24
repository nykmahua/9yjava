package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.platform.*;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentTypeVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformVO;

import java.util.List;

/**
 * <p>
 * 想定平台表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 10:02:03
 */
public interface IScenarioPlatformService extends IService<ScenarioPlatform> {

    /**
     * 保存平台信息
     * @param data 数据
     */
    void saveScenarioPlatform(ScenarioPlatformAddForm data);

    /**
     * 查询想定平台列表
     * @param platformSearchForm 数据
     * @return 平台列表 VO
     */
    List<ScenarioPlatformVO> selectScenarioPlatformVOList(ScenarioPlatformSearchForm platformSearchForm);

    /**
     * 编辑平台参数
     * @param editPara 编辑参数
     */
    void editPlatformParams(ScenarioEditPlatformParamForm editPara) throws Exception;

    /**
     * 根据想定 ID 获取所有平台名称
     * @param scenarioId 想定ID
     * @return 平台名称列表
     */
    List<String> selectScenarioPlatformNameByScenarioId(Long scenarioId);

    /**
     * 根据平台 ID 和想定 ID 查询平台列表
     * @param platformIdList 平台 ID
     * @param scenarioId 想定 ID
     * @return 平台列表
     */
    List<ScenarioPlatform> selectScenarioPlatformByPlatformId(List<Long> platformIdList,Long scenarioId);

    /**
     * 根据平台 ID 和想定 ID 查询平台列表
     * @param platformIdList 平台 ID
     * @param scenarioId 想定 ID
     * @return 平台名称列表
     */
    List<String> selectScenarioPlatformNameByPlatformIdAndScenarioId(List<Long> platformIdList,Long scenarioId);

    /**
     * 根据平台名称 和 想定 ID 查询平台 ID
     * @param platform 平台名称
     * @param scenarioId 想定 ID
     * @return 平台 ID
     */
    Long getByPlatformNameAndScenarioId(String platform, Long scenarioId);

    /**
     * 根据想定 ID 查询平台列表
     * @param scenarioId 想定 ID
     * @return 想定平台列表数据
     */
    List<ScenarioPlatform> selectListByScenarioId(Long scenarioId);

    /**
     * 查询平台信息
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @return 平台详情信息
     */
    ScenarioPlatformInfoVO getScenarioPlatformInfoVO(Long scenarioId, Long platformId);

    /**
     * 获取平台类型
     * @param scenarioPlatformTypeForm 查询数据
     * @return 平台类型列表
     */
    List<String> getPlatformType(ScenarioPlatformTypeForm scenarioPlatformTypeForm);

    /**
     * 获取组件类型列表
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @return 组件类型列表数据
     */
    ScenarioPlatformComponentTypeVO getComponentTypeList(Long scenarioId, Long platformId);

    List<ScenarioPlatformVO> getNotAllocatedRoutePlanPlatform(Long scenarioId);
}