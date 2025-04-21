package com.vire.code.scenario.module.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.scenario.module.entity.model.BehaviorNode;
import com.vire.code.scenario.module.mapper.BehaviorNodeMapper;
import com.vire.code.scenario.module.service.IBehaviorNodeService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/26 17:44
 */
@Service
public class BehaviorNodeServiceImpl extends ServiceImpl<BehaviorNodeMapper, BehaviorNode> implements IBehaviorNodeService {

    @Override
    public Map<String, BehaviorNode> infoMap(Long libraryId) {
        return list(new LambdaQueryWrapper<BehaviorNode>()
                .eq(BehaviorNode::getLibraryId, libraryId)
                .eq(BehaviorNode::getIsDeleted, CommonConstants.FALSE))
                .stream().collect(Collectors.toMap(BehaviorNode::getName, a -> a, (a1, a2) -> a2));
    }
}
