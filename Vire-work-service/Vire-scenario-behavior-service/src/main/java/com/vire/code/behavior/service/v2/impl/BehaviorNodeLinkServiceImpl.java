package com.vire.code.behavior.service.v2.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSaveRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkTree;
import com.vire.code.behavior.entity.vo.v2.script.BehaviorScriptJSONVO;
import com.vire.code.behavior.mapper.v2.BehaviorNodeLinkMapper;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.exception.ServiceException;
import org.springframework.stereotype.Service;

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
    public Long create(BehaviorNodeLinkSaveRequest request) {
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


    private void validateNameExist(String name,Long id) {
        LambdaQueryWrapper<BehaviorNodeLink> queryWrapper = Wrappers.lambdaQuery(BehaviorNodeLink.class);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("行为与节点关联表名称已存在");
        }
    }

    private BehaviorNodeLink validateExist(Long id) {
        BehaviorNodeLink behaviorNodeLink = getById(id);
        if (ObjectUtil.isNull(behaviorNodeLink)) {
            throw new ServiceException("行为与节点关联表不存在");
        }
        return behaviorNodeLink;
    }
}
