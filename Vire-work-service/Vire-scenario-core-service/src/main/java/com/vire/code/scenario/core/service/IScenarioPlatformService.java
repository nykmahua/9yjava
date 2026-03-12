package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.platform.*;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioForceComposition;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformBaseVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformComponentTypeVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.ScenarioPlatformVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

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
     *
     * @param data 数据
     * @return
     */
    Long saveScenarioPlatform(ScenarioPlatformAddForm data);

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
     * @param scenarioId 想定 ID
     * @param platformIdList 平台 ID
     * @return 平台列表
     */
    List<ScenarioPlatform> selectListByScenarioIdAndPlatformId(Long scenarioId,Collection<Long> platformIdList);

    /**
     * 根据平台 ID 和想定 ID 查询平台列表
     * @param scenarioId 想定 ID
     * @param platformIdList 平台 ID
     * @return 平台名称列表
     */
    List<String> selectListNameByScenarioIdAndPlatformId(Long scenarioId,Collection<Long> platformIdList);

    /**
     * 根据平台 ID 和想定 ID 查询平台 Map
     * @param scenarioId 想定 ID
     * @param platformIdList 平台 ID
     * @return 平台 Map
     */
    Map<Long,ScenarioPlatform> selectMapByScenarioIdAndPlatformId(Long scenarioId, Collection<Long> platformIdList);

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

    List<ScenarioPlatformBaseVO> getNotAllocatedRoutePlanPlatform(Long scenarioId);

    /**
     * 删除平台
     * @param scenarioPlatformDeleteForm 删除条件数据
     */
    void delete(ScenarioPlatformDeleteForm scenarioPlatformDeleteForm);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     * @param platformId 平台 ID
     */
    Long copy(Long scenarioId, Long newScenarioId,Long versionId,Long platformId);

    /**
     * 生成平台名称
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     * @param platformType 平台类型
     * @return 平台名称
     */
    String generalPlatformName(Long scenarioId,Long versionId, String platformType);

    /**
     * 处理平台类型数据
     * @param platformTypeId 平台类型 ID
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     * @return
     */
    String handlerPlatformType(Long platformTypeId, Long platformId,Long scenarioId,Long versionId);

    /**
     * 校验名称是否存在
     * @param businessId 业务 ID
     * @param businessName 业务名称
     * @return 是否存在
     */
    boolean externalValidateNameExist(Long businessId, String businessName);

    /**
     * 添加平台
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     * @param side 阵营
     * @param platformTypeId 平台类型 ID
     * @param forceCompositionList 兵力编成数据
     */
    void saveScenarioPlatform(Long scenarioId, Long versionId, String side, Long platformTypeId, List<ScenarioForceComposition> forceCompositionList);

    /**
     * 更新平台
     * @param platformEditForm 更新参数
     */
    void update(ScenarioPlatformEditForm platformEditForm);

    /**
     * 获取平台或平台类型的父级
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @return 平台或平台类型的父级
     */
    List<ScenarioPlatformBaseVO> getPlatformOrTypeParents(Long scenarioId, Long platformId);

    /**
     * 复制平台
     * @param scenarioPlatformCopyForm 复制数据
     */
    void copyPlatform(ScenarioPlatformCopyForm scenarioPlatformCopyForm);

    /**
     * 删除平台
     * @param scenarioId 想定 ID
     * @param forceCompositionId 兵力编成 ID
     */
    void deletePlatformByForceCompositionId(Long scenarioId,Long forceCompositionId);

    /**
     * 编辑平台路径
     * @param scenarioPlatformRoutePlanEditForm 编辑参数
     */
    void editPlatformRoutePlan(ScenarioPlatformRoutePlanEditForm scenarioPlatformRoutePlanEditForm);

    /**
     * 根据想定 ID 查询所有平台，平台组件只获取设备
     * @param scenarioId 想定 ID
     * @return 平台数据
     */
    List<ScenarioPlatformVO> selectListOnlyCommByScenarioId(Long scenarioId);

    /**
     * 根据想定 ID 查询平台信息
     * @param scenarioId 想定 ID
     * @return 平台 MAP
     */
    Map<String, ScenarioPlatform> selectMapByScenarioId(Long scenarioId);
}
