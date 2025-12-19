package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.ScenarioPlatform;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;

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
     * @param scenarioEditId 想定编辑 ID
     * @param para 数据
     * @return
     */
    List<PlatformVo> selectScenarioPlatformVO(String scenarioEditId, PlatformListPara para);

    /**
     * 编辑平台参数
     * @param editPara
     */
    void editPlatformParams(EditPlatformParamPara editPara) throws Exception;

    /**
     * 转到平台脚本
     * @param para
     * @return
     */
    JsonNode goToPlatformScript(GoToPlatformPara para);

    /**
     * 获取平台组件
     * @param para
     * @return
     */
    JsonNode getPlatformComponent(GetPlatComponentManagerInfoPara para);

    /**
     * 根据想定ID 查询平台
     * @param scenarioId 想定ID
     * @return
     */
    List<ScenarioPlatform> selectScenarioPlatformByScenarioId(Long scenarioId);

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
    void addPlatformComponent(AddPlatOrTypeComponentPara para);
}