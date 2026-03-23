package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkBatchSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeJSONVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkTree;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorScriptJSONVO;
import com.vire.code.behavior.mapper.v2.BehaviorNodeLinkMapper;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(BehaviorNodeLinkBatchSaveRequest request) {
        // 删除
        delete(request.getBehaviorId());
        // 保存
        BehaviorNodeJSONVO behaviorNodeJSONVO = JSONObject.parseObject(request.getBehaviorJSON(), BehaviorNodeJSONVO.class);
        List<BehaviorNodeLink> behaviorNodeLinkList = buildBehaviorNodeLinkList(behaviorNodeJSONVO,request.getBehaviorId());
        saveBatch(behaviorNodeLinkList);
    }

    @Override
    public Long createBehaviorNodeLink(BehaviorNodeLinkSaveRequest request) {
        BehaviorNodeLink behaviorNodeLink = BeanUtil.toBean(request,BehaviorNodeLink.class);
        save(behaviorNodeLink);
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
        List<BehaviorNodeLinkTree> behaviorNodeLinkTrees = BeanUtil.copyToList(behaviorNodeLinkList, BehaviorNodeLinkTree.class);
        return doBuildBehaviorNodeLinkTree(behaviorNodeLinkTrees);
    }

    private List<BehaviorNodeLink> buildBehaviorNodeLinkList(BehaviorNodeJSONVO behaviorNodeJSONVO,Long behaviorId) {
        List<BehaviorNodeLink> result = new ArrayList<>();

        List<BehaviorNodeJSONVO.BehaviorNode> nodes = behaviorNodeJSONVO.getNodes();

        BehaviorNodeLink link;
        for (BehaviorNodeJSONVO.BehaviorNode node : nodes) {
            link = new BehaviorNodeLink();
            result.add(link);
            link.setNodeName(node.getNodeName());
            link.setNodeNameCn(node.getNodeChineseName());
            link.setBehaviorId(behaviorId);
            link.setNodeType(node.getNodeType());
            link.setParentId(node.getParentId());
            link.setSort(node.getOrder());
            link.setScript(node.getScript());
            link.setExtraScript(node.getRawContent());
            if (CollUtils.isNotEmpty(node.getVariables())) {
                link.setVariables(JSONObject.toJSONString(node.getVariables()));
            }
        }
        return result;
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
