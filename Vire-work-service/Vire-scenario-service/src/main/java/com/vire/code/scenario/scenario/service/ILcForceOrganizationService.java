package com.vire.code.scenario.scenario.service;

import com.vire.code.base.utils.TreeUtil;
import com.vire.code.scenario.scenario.entity.vo.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface ILcForceOrganizationService {

    /**
     * 解析word文档
     *
     * @param file
     */
    void analysisWord(MultipartFile file);

    /**
     * 查询字典类型
     *
     * @param dictType
     * @return
     */
    List<LcForceDictVo> getDict(String dictType, Long parentId);

    /**
     * 实力统计新增
     *
     * @param reqVo
     */
    Long add(LcForceReqVo reqVo);

    /**
     * 实力统计修改
     *
     * @param reqVo
     */
    void update(LcForceReqVo reqVo);

    /**
     * 部队编制树形结构
     *
     * @return
     */
    List<TreeUtil.Node<LcForceOrgVo>> listTree(LcForceSearchVo searchVo);

    /**
     * 查询当前单位下的装备实力
     *
     * @return
     */
    List<LcForceEquipmentQueryVo> listEquipmentByForceId(Long forceId);

    /**
     * 实力统计详情
     *
     * @param relId
     * @return
     */
    LcForceResVo detail(Long relId);

    /**
     * 实力统计删除
     *
     * @param relId
     */
    void delete(Long relId);

    /**
     * 模型信息新增
     *
     * @param reqVo
     * @return
     */
    Long addModuleInfo(LcForceModelInfoVo reqVo);

    /**
     * 模型信息修改
     *
     * @param reqVo
     * @return
     */
    Long updateModuleInfo(LcForceModelInfoVo reqVo);

    /**
     * 模型信息获取
     *
     * @param moduleName
     * @return
     */
    List<LcForceModelHandleVo> getModuleInfo(String moduleName);

    /**
     * 模型信息删除
     *
     * @param moduleId
     */
    void deleteModuleInfo(Long moduleId);

    /**
     * 载荷新增
     *
     * @param reqVo
     */
    void addPayload(LcForcePayloadListVo reqVo);

    /**
     * 载荷修改
     *
     * @param reqVo
     */
    void updatePayload(LcForcePayloadListVo reqVo);

    /**
     * 载荷查询
     *
     * @return
     */
    List<LcForcePayloadListVo> getPayload();

    /**
     * 载荷删除
     *
     * @param payloadMountingId
     * @param conditionId
     */
    void deletePayload(Long payloadMountingId, Long conditionId);

    /**
     * 统计图数据
     *
     * @param reqVo
     * @return
     */
    Map<String, Map<String, LcForceCountVo>> count(LcForceOrgReqVo reqVo);

    /**
     * 导出
     *
     * @param response
     */
    void exportExcel(HttpServletResponse response);

    /**
     * 导入
     *
     * @param file
     */
    void importExcel(MultipartFile file);

    /**
     * 删除扩展
     *
     * @param expandId
     */
    void deleteExpand(Long expandId);

    /**
     * 删除装备
     *
     * @param equipmentId
     */
    void deleteEquipment(Long equipmentId);
}
