package com.vire.code.scenario.scenario.service;

import com.vire.code.base.utils.TreeUtil;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationLayoutVo;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationPlatformInfoVo;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationTreeVo;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/4 10:04
 */
public interface ITroopFormationService {
    /**
     * 添加编组
     */
    TroopFormationTreeVo addGroup(TroopFormationAddGroupReq req);

    /**
     * 添加兵力到编组
     */
    TroopFormationTreeVo addTroopToGroup(TroopFormationAddTroopReq req);

    /**
     * 关联编组
     */
    void associateGroup(TroopFormationAssociateGroupReq req);

    /**
     * 获取兵力树
     */
    List<TreeUtil.Node<TroopFormationTreeVo>> getTree(Long libraryId);

    /**
     * 获取节点布局
     */
    List<TroopFormationLayoutVo> getLayoutByParentRelationId(Long relationId);

    /**
     * 删除树节点
     */
    void deleteByRelationId(Long relationId, String scenarioEditId);

    /**
     * 编辑编组信息
     */
    TroopFormationTreeVo editAll(TroopFormationEditAllReq req);

    /**
     * 编辑单个布局的位置
     */
    void editSingleLayout(TroopFormationEditSingleLayoutReq req);

    /**
     * 添加编组到想定中
     */
    void addToScenario(TroopFormationAddToScenarioReq req);

    /**
     * 更新平涂部署位置信息
     * @param jsonInfo
     * @param scenarioEdit
     * @return
     */
    String updateJsonInfo(UpdateJsonInfo jsonInfo, String scenarioEdit);


    List<TroopFormationPlatformInfoVo> getTroopFormationPlatformInfo(Long scenarioId);


    /**
     * 平移整个编组
     * @param scenarioEditId 想定编辑id
     * @param form 参数
     * @return
     */
    String updatePlatNameByPosition(String scenarioEditId, UpdatePlatPositionForm form);


    /**
     * 删除平台编组信息
     * @param scenarioEditId
     * @param id
     * @return
     */
    String delPlatNameByPlatId(String scenarioEditId, Long id);

    int updateGroup(TroopFormationAddToScenarioReqName req);
}
