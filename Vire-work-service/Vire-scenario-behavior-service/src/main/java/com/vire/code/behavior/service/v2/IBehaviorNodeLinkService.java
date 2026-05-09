package com.vire.code.behavior.service.v2;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkBatchSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkTree;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorScriptJSONVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 行为与节点关联表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-16 16:30:30
 */
public interface IBehaviorNodeLinkService extends IService<BehaviorNodeLink> {


    /**
     * 新增行为节点信息(批量)
     * @param request 新增数据
     */
    void create(BehaviorNodeLinkBatchSaveRequest request);

    /**
     * 新增行为节点信息(单个)
     * @param request 新增数据
     * @return ID
     */
    Long createBehaviorNodeLink(BehaviorNodeLinkSaveRequest request);

    /**
     * 根据行为 ID 查询行为节点信息
     * @param behaviorIds 行为 ID
     * @return 行为节点信息
     */
    Map<Long, List<BehaviorNodeLinkInfoVO>> selectMapByBehaviorIds(List<Long> behaviorIds);

    /**
     * 根据行为 ID 查询行为节点信息
     * @param behaviorId 行为 ID
     * @return 行为节点信息
     */
    List<BehaviorNodeLink> selectListByBehaviorId(Long behaviorId);

    /**
     * 构建为树节点
     * @param behaviorNodeLinkList 节点信息
     * @return 树节点
     */
    List<BehaviorNodeLinkTree> buildBehaviorNodeLinkTree(List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> behaviorNodeLinkList);


    List<BehaviorNodeLinkTree> doBuildBehaviorNodeLinkTree(List<BehaviorNodeLinkTree> nodeList);
}
