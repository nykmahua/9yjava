package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorParamSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkBatchSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import com.vire.code.behavior.entity.model.v2.NodeLibrary;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeJSONVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkTree;
import com.vire.code.behavior.entity.vo.v2.node.library.NodeLibraryInfoVO;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorScriptJSONVO;
import com.vire.code.behavior.enums.v2.BehaviorNodeTypeEnum;
import com.vire.code.behavior.enums.v2.BehaviorParamBusinessTypeEnum;
import com.vire.code.behavior.mapper.v2.BehaviorNodeLinkMapper;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.behavior.service.v2.IBehaviorParamService;
import com.vire.code.behavior.service.v2.INodeLibraryService;
import com.vire.code.exception.ServiceException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 行为与节点关联表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-16 16:30:30
 */
@Service
public class BehaviorNodeLinkServiceImpl extends ServiceImpl<BehaviorNodeLinkMapper, BehaviorNodeLink> implements IBehaviorNodeLinkService {


    @Resource
    private IBehaviorParamService behaviorParamService;

    @Resource
    private INodeLibraryService nodeLibraryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(BehaviorNodeLinkBatchSaveRequest request) {
        // 删除
        delete(request.getBehaviorId());

        BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest behaviorNodeLinkRequests = request.getBehaviorNodeLinkRequests();
        recursionSaveBehaviorNodeLink(behaviorNodeLinkRequests,request.getBehaviorId(),0L);
    }

    private void recursionSaveBehaviorNodeLink(BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest behaviorNodeLinkRequests, Long behaviorId, Long parentId) {
        if (ObjectUtil.isEmpty(behaviorNodeLinkRequests)) {
            return;
        }
        BehaviorNodeLink behaviorNodeLink = new BehaviorNodeLink();
        behaviorNodeLink.setParentId(parentId);
        behaviorNodeLink.setBehaviorId(behaviorId);

        // 如果是逻辑节点
        if (BehaviorNodeTypeEnum.isLogicalNode(behaviorNodeLinkRequests.getNodeType())) {
            behaviorNodeLink.setNodeName(BehaviorNodeTypeEnum.getScript(behaviorNodeLinkRequests.getNodeType()));
            behaviorNodeLink.setNodeNameCn(BehaviorNodeTypeEnum.getInfo(behaviorNodeLinkRequests.getNodeType()));
        } else if (BehaviorNodeTypeEnum.ROOT.getCode().equals(behaviorNodeLinkRequests.getNodeType())) {
            behaviorNodeLink.setNodeName("ROOT");
        } else {
            // 普通节点查询数据库
            NodeLibraryInfoVO nodeLibraryInfoVO = nodeLibraryService.getInfo(behaviorNodeLinkRequests.getNodeId());
            behaviorNodeLink.setNodeName(nodeLibraryInfoVO.getNodeName());
        }
        save(behaviorNodeLink);
        List<BehaviorParamSaveRequest> variables = behaviorNodeLinkRequests.getVariables();
        List<BehaviorParam> behaviorParams = BeanUtil.copyToList(variables, BehaviorParam.class);
        behaviorParamService.saveBehaviorParam(behaviorParams,behaviorNodeLink.getId(),BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType());

        List<BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest> children = behaviorNodeLinkRequests.getChildren();
        for (BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest child : children) {
            recursionSaveBehaviorNodeLink(child,behaviorId,parentId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBehaviorNodeLink(BehaviorNodeLinkSaveRequest request) {
        BehaviorNodeLink behaviorNodeLink = BeanUtil.toBean(request,BehaviorNodeLink.class);
        save(behaviorNodeLink);

        behaviorParamService.saveBehaviorParam(request.getVariables(),behaviorNodeLink.getId(), BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType());
        return behaviorNodeLink.getId();
    }

    @Override
    public Map<Long, List<BehaviorNodeLink>> selectMapByBehaviorIds(List<Long> behaviorIds) {
        List<BehaviorNodeLink> behaviorNodeLinkList = selectListByBehaviorIds(behaviorIds);
        return CollUtils.groupBy(behaviorNodeLinkList,BehaviorNodeLink::getBehaviorId);
    }

    @Override
    public List<BehaviorNodeLink> selectListByBehaviorId(Long behaviorId) {
        if (ObjectUtil.isNull(behaviorId))  {
            return Collections.emptyList();
        }
        return selectListByBehaviorIds(Collections.singletonList(behaviorId));
    }

    @Override
    public List<BehaviorNodeLinkTree> buildBehaviorNodeLinkTree(List<BehaviorScriptJSONVO.BehaviorNodeLinkInfo> behaviorNodeLinkList) {
        List<BehaviorNodeLinkTree> behaviorNodeLinkTrees = behaviorNodeLinkList.stream().map(item -> {
            BehaviorNodeLinkTree behaviorNodeLinkTree = new BehaviorNodeLinkTree();
            BeanUtils.copyProperties(item, behaviorNodeLinkTree);
            behaviorNodeLinkTree.setVariables(item.getVariables());
            return behaviorNodeLinkTree;
        }).collect(Collectors.toList());
        return doBuildBehaviorNodeLinkTree(behaviorNodeLinkTrees);
    }


    private void delete(Long behaviorId) {
        LambdaQueryWrapper<BehaviorNodeLink> queryWrapper = Wrappers.lambdaQuery(BehaviorNodeLink.class);
        queryWrapper.eq(BehaviorNodeLink::getBehaviorId,behaviorId);
        remove(queryWrapper);
    }

    private List<BehaviorNodeLinkTree> doBuildBehaviorNodeLinkTree(List<BehaviorNodeLinkTree> nodeList) {
        if (CollUtils.isEmpty(nodeList)) {
            return Collections.emptyList();
        }
        // 1.按 parentId 分组
        Map<Long, List<BehaviorNodeLinkTree>> parentMap = CollUtils.groupBy(nodeList, BehaviorNodeLinkTree::getParentId);
        // 2.给每个节点设置子节点
        nodeList.forEach(node -> node.setChildren(parentMap.get(node.getId())));
        // 3.过滤出根节点
        return CollUtils.filter(nodeList,node -> ((Long) 0L).equals(node.getParentId()));
    }

    private List<BehaviorNodeLink> selectListByBehaviorIds(List<Long> behaviorIds) {
        LambdaQueryWrapper<BehaviorNodeLink> queryWrapper = Wrappers.lambdaQuery(BehaviorNodeLink.class)
                .in(BehaviorNodeLink::getBehaviorId, behaviorIds);
        return list(queryWrapper);
    }

}
