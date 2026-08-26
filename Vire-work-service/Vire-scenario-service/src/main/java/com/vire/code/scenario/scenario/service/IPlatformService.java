package com.vire.code.scenario.scenario.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.PlatformDetailVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformTypeVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 平台基础信息 服务类
 * </p>
 *
 * @author vire
 * @date 2024-05-11 09:52:09
 */
public interface IPlatformService {

    /**
     * 保存平台
     *
     * @return
     */
    PlatformVo savePlatform(PlatformAddForm data);

    PlatformVo savePlatformFromLibrary(PlatformAddForm data);

    /**
     * 批量添加平台
     */
    void addMultiPlatform(PlatformMultiAddForm form);

    String getGenName(Set<String> platformNames, String prefix);

    String getGenNameNumber(Set<String> platformNames, String prefix, Integer number);

    /**
     * 复制平台
     */
    void copyPlatform(PlatformCopyRequest request);

    void deleteByPlatformName(PlatformDeletePara para);

    void deletePlatformBatch(PlatformDeleteBatchPara para);

    List<PlatformVo> purePlatformList(String scenarioEditId);

    /**
     * 平台列表
     */
    List<PlatformVo> platformList(String scenarioEditId, PlatformListPara para);

    Map<String, PlatformTypeVo> getTypeVOMap(String scenarioEditId);

    PlatformVo getSinglePlatform(String scenarioEditId, String platformName);

    /**
     * 编辑平台参数
     */
    void editPlatformParams(EditPlatformParamPara editPara);


    /**
     * 获取平台所有组件和参数
     */
    PlatformDetailVo getPlatformAndParameters(PlatformDetailPara para);


    void editPlatformComponentScriptVar(EditPlatformComponentPara para);

    JsonNode getPlatComponentManagerInfo(GetPlatComponentManagerInfoPara para);

    JsonNode getPlatTypeComponentManagerInfo(GetPlatTypeComponentManagerInfoPara para);

    JsonNode getPlatSensorParam(GetPlatSensorParamReq para);

    JsonNode getAllPlatSensorParam(GetAllPlatSensorParamReq para);

    JsonNode getPlatSensorDetectParam(GetPlatSensorDetectParamReq para);

    void editPlatformComponent(EditPlatformComponentPara para);

    /**
     * 为平台或平台类型添加组件
     */
    void addPlatOrTypeComponent(AddPlatOrTypeComponentPara para);

    /**
     * 为平台或平台类型删除组件
     */
    void deletePlatOrTypeComponent(DeletePlatOrTypeComponentPara para);

    /**
     * 为平台或平台类型删除组件
     */
    void editPlatOrTypeComponent(EditPlatOrTypeComponentPara para);

    /**
     * 获取想定所有平台的发射机
     */
    List<TreeUtil.Node<JsonNode>> getScenarioXmtrParametersTree(String scenarioEditId, boolean hasXmtr);

    /**
     * 获取辐射源轨迹
     */
    List<JsonNode> GetScenarioXmtrPosWithTimelineList(GetScenarioXmtrPosWithTimelineListPara para);

    void createEquivalentPlatform(EquivalentPlatformCreateRequest request);

    void removeEquivalentPlatform(EquivalentPlatformRemoveRequest request);


}
