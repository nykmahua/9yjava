package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.model.GroupMember;
import com.vire.code.scenario.scenario.mapper.GroupMemberMapper;
import com.vire.code.scenario.scenario.service.IGroupMemberService;
import org.springframework.stereotype.Service;

/**
 * @author luohuanran@vire.cn
 * @date 2025/2/26 16:07
 */
@Service
public class GroupMemberServiceImpl extends ServiceImpl<GroupMemberMapper, GroupMember> implements IGroupMemberService {
}
