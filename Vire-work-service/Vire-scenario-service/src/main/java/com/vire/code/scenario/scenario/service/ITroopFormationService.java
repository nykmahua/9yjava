package com.vire.code.scenario.scenario.service;

import com.vire.code.base.utils.TreeUtil;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationLayoutVo;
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
    void deleteByRelationId(Long relationId);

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
}
