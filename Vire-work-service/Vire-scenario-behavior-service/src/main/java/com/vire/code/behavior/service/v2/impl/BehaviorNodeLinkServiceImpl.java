package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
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
import com.vire.code.behavior.entity.vo.v2.behavior.library.BehaviorParamInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeJSONVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkInfoVO;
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
import java.util.*;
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

        BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest behaviorNodeLinkRequests = convertBehaviorLinkRequest(request.getBehaviorJSON());
        recursionSaveBehaviorNodeLink(behaviorNodeLinkRequests,request.getBehaviorId(),0L,0);
    }

    private BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest convertBehaviorLinkRequest(String behaviorJSON) {
        JSONObject jsonObject = JSON.parseObject(behaviorJSON);
        if (!jsonObject.containsKey("nodes")) {
            throw new ServiceException("节点数据为空");
        }
        JSONArray nodes = jsonObject.getJSONArray("nodes");

        List<BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest> requests = new ArrayList<>();

        BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest behaviorNodeLinkRequest;
        for (Object node : nodes) {
            JSONObject nodeJSON = (JSONObject) node;
            String nodeId = nodeJSON.getString("nodeId");
            Integer nodeType = nodeJSON.getInteger("nodeType");
            JSONArray variables = nodeJSON.getJSONArray("variables");
            String parentId = nodeJSON.getString("parentId");
            String nodeName = nodeJSON.getString("nodeName");
            String nodeChineseName = nodeJSON.getString("nodeChineseName");
            if ("root".equals(parentId)) {
                parentId = "0";
            }

            behaviorNodeLinkRequest = new BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest();
            requests.add(behaviorNodeLinkRequest);
            behaviorNodeLinkRequest.setNodeId(Long.valueOf(nodeId));
            behaviorNodeLinkRequest.setNodeType(nodeType);
            behaviorNodeLinkRequest.setParentId(Long.valueOf(parentId));
            behaviorNodeLinkRequest.setNodeName(nodeName);
            behaviorNodeLinkRequest.setNodeNameCn(nodeChineseName);

            if (variables == null || variables.isEmpty()) {
                continue;
            }

            List<BehaviorParamSaveRequest> paramList = new ArrayList<>();
            behaviorNodeLinkRequest.setVariables(paramList);
            BehaviorParamSaveRequest param;
            for (Object variable : variables) {
                JSONObject variableJSON = (JSONObject) variable;
                param = new BehaviorParamSaveRequest();

                if (variableJSON.containsKey("value")) {
                    param.setParamValue(variableJSON.getString("value"));
                }
                if (variableJSON.containsKey("isExtern")) {
                    param.setIsEditable(Boolean.parseBoolean(variableJSON.getString("isExtern")) ? "1" : "0");
                }
                if (variableJSON.containsKey("declaration")) {
                    param.setParamName(variableJSON.getString("declaration"));
                }
                if (variableJSON.containsKey("type")) {
                    param.setParamType(variableJSON.getString("type"));
                }
                if (variableJSON.containsKey("label")) {
                    param.setLabel(variableJSON.getString("label"));
                }
                if (variableJSON.containsKey("unit")) {
                    param.setParamUnit(variableJSON.getString("unit"));
                }
                paramList.add(param);
            }
        }

        List<BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest> nodeLinkRequests = buildBehaviorNodeLinkRequestTree(requests, 0L);
        return nodeLinkRequests.get(0);
    }

    private List<BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest> buildBehaviorNodeLinkRequestTree(List<BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest> requests,Long rootParentId) {
        if (CollUtils.isEmpty(requests)) {
            return Collections.emptyList();
        }
        // 1.按 parentId 分组
        Map<Long, List<BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest>> groupByParentId = CollUtils.groupBy(requests, BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest::getParentId);
        // 2.给每个节点设置 children
        requests.forEach(node -> {
            List<BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest> children = groupByParentId.get(node.getNodeId());
            if (CollUtils.isNotEmpty(children)) {
                node.setChildren(children);
            }
        });
        // 3.返回根节点
        return CollUtils.filter(requests,node -> Objects.equals(node.getParentId(),rootParentId));
    }

    private void recursionSaveBehaviorNodeLink(BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest behaviorNodeLinkRequests, Long behaviorId, Long parentId,Integer parentNodeType) {
        if (ObjectUtil.isEmpty(behaviorNodeLinkRequests)) {
            return;
        }
        BehaviorNodeLink behaviorNodeLink = BeanUtil.toBean(behaviorNodeLinkRequests,BehaviorNodeLink.class);
        behaviorNodeLink.setParentId(parentId);
        behaviorNodeLink.setBehaviorId(behaviorId);

        if (BehaviorNodeTypeEnum.ROOT.getCode().equals(behaviorNodeLinkRequests.getNodeType())) {
            behaviorNodeLink.setNodeName("ROOT");
        } else if (!BehaviorNodeTypeEnum.isLogicalNode(behaviorNodeLinkRequests.getNodeType())) {
            String fullPath = BehaviorNodeTypeEnum.getFullPath(parentNodeType,behaviorNodeLink.getNodeName());
            behaviorNodeLink.setFullPath(fullPath);
        }
        save(behaviorNodeLink);
        List<BehaviorParamSaveRequest> variables = behaviorNodeLinkRequests.getVariables();
        if (CollUtils.isNotEmpty(variables)) {
            List<BehaviorParam> behaviorParams = BeanUtil.copyToList(variables, BehaviorParam.class);
            behaviorParamService.saveBehaviorParam(behaviorParams,behaviorNodeLink.getId(),BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType());
        }

        List<BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest> children = behaviorNodeLinkRequests.getChildren();
        if (CollUtils.isEmpty(children)) {
            return;
        }
        for (BehaviorNodeLinkBatchSaveRequest.BehaviorNodeLinkRequest child : children) {
            recursionSaveBehaviorNodeLink(child,behaviorId,parentId,behaviorNodeLink.getNodeType());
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
    public Map<Long, List<BehaviorNodeLinkInfoVO>> selectMapByBehaviorIds(List<Long> behaviorIds) {
        List<BehaviorNodeLink> behaviorNodeLinkList = selectListByBehaviorIds(behaviorIds);
        List<BehaviorNodeLinkInfoVO> behaviorNodeLinkInfoList = buildBehaviorNodeLinkInfoVO(behaviorNodeLinkList);
        return CollUtils.groupBy(behaviorNodeLinkInfoList,BehaviorNodeLinkInfoVO::getBehaviorId);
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

    @Override
    public List<BehaviorNodeLinkTree> doBuildBehaviorNodeLinkTree(List<BehaviorNodeLinkTree> nodeList) {
        if (CollUtils.isEmpty(nodeList)) {
            return Collections.emptyList();
        }
        // 1.按 parentId 分组
        Map<Long, List<BehaviorNodeLinkTree>> parentMap = CollUtils.groupBy(nodeList, BehaviorNodeLinkTree::getParentId);
        // 2.给每个节点设置子节点
        nodeList.forEach(node -> {
            node.setChildren(parentMap.get(node.getId()));
            node.setUniqueId(UUID.randomUUID().toString());
        });
        // 3.过滤出根节点
        return CollUtils.filter(nodeList,node -> ((Long) 0L).equals(node.getParentId()));
    }

    private List<BehaviorNodeLink> selectListByBehaviorIds(List<Long> behaviorIds) {
        LambdaQueryWrapper<BehaviorNodeLink> queryWrapper = Wrappers.lambdaQuery(BehaviorNodeLink.class)
                .in(BehaviorNodeLink::getBehaviorId, behaviorIds);
        return list(queryWrapper);
    }

    private List<BehaviorNodeLinkInfoVO> buildBehaviorNodeLinkInfoVO(List<BehaviorNodeLink> behaviorNodeLinkList) {
        if (CollUtils.isEmpty(behaviorNodeLinkList)) {
            return Collections.emptyList();
        }
        List<Long> behaviorNodeLinkIdList = CollUtils.mapToList(behaviorNodeLinkList, BehaviorNodeLink::getId);
        Map<Long, List<BehaviorParam>> nodeLinkParamMap = behaviorParamService.selectBehaviorParamByBusinessIdAndBusinessType(behaviorNodeLinkIdList, BehaviorParamBusinessTypeEnum.NODE_LINK.getBusinessType());

        return CollUtils.mapToList(behaviorNodeLinkList,item -> {
            BehaviorNodeLinkInfoVO bean = BeanUtil.toBean(item, BehaviorNodeLinkInfoVO.class);
            if (nodeLinkParamMap.containsKey(bean.getId())) {
                List<BehaviorParam> behaviorParams = nodeLinkParamMap.get(bean.getId());
                List<BehaviorParamInfoVO> paramInfoVOS = BeanUtil.copyToList(behaviorParams, BehaviorParamInfoVO.class);
                bean.setVariables(paramInfoVOS);
            }
            return bean;
        });
    }

}
