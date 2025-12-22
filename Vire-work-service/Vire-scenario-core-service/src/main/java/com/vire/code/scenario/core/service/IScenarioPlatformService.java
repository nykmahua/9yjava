package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.core.entity.form.scenario.GoToPlatformPara;
import com.vire.code.scenario.core.entity.form.scenario.platform.*;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.vo.PlatformScriptLocationVO;
import com.vire.code.scenario.core.entity.vo.scenario.platform.PlatformVO;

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
    void saveScenarioPlatform(PlatformAddForm data);

    /**
     * 查询想定平台列表
     * @param platformSearchForm 数据
     * @return
     */
    List<PlatformVO> selectScenarioPlatformVOList(PlatformSearchForm platformSearchForm);

    /**
     * 编辑平台参数
     * @param editPara
     */
    void editPlatformParams(EditPlatformParamForm editPara) throws Exception;

    /**
     * 转到平台脚本
     * @param para
     * @return
     */
    PlatformScriptLocationVO goToPlatformScript(GoToPlatformPara para);

    /**
     * 获取平台组件
     * @param para
     * @return
     */
    JsonNode getPlatformComponent(PlatformComponentInfoForm para);

    /**
     * 根据想定 ID 获取所有平台名称
     * @param scenarioId 想定ID
     * @return
     */
    List<String> selectScenarioPlatformNameByScenarioId(Long scenarioId);

    /**
     * 根据平台 ID 和想定 ID 查询平台列表
     * @param platformIdList 平台 ID
     * @param scenarioId 想定 ID
     * @return
     */
    List<ScenarioPlatform> selectScenarioPlatformByPlatformId(List<Long> platformIdList,Long scenarioId);

    /**
     * 根据平台 ID 和想定 ID 查询平台列表
     * @param platformIdList 平台 ID
     * @param scenarioId 想定 ID
     * @return
     */
    List<String> selectScenarioPlatformNameByPlatformIdAndScenarioId(List<Long> platformIdList,Long scenarioId);

    /**
     * 根据平台名称 和 想定 ID 查询平台 ID
     * @param platform 平台名称
     * @param scenarioId 想定 ID
     * @return
     */
    Long getByPlatformNameAndScenarioId(String platform, Long scenarioId);

    /**
     * 添加平台组件
     * @param para 数据
     */
    void addPlatformComponent(PlatformComponentAddForm para);

    /**
     * 根据想定 ID 查询平台列表
     * @param scenarioId 想定 ID
     * @return
     */
    List<ScenarioPlatform> selectListByScenarioId(Long scenarioId);
}