package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.base.entity.form.CurrentPasswordVerifyForm;
import com.vire.code.base.entity.req.RecycleAddForm;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.base.utils.LockUtils;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.ResultHandleUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.service.IRecycleService;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.convert.IGroupConvert;
import com.vire.code.scenario.scenario.entity.dto.GroupScenarioCountDto;
import com.vire.code.scenario.scenario.entity.form.GroupAddForm;
import com.vire.code.scenario.scenario.entity.form.GroupEditForm;
import com.vire.code.scenario.scenario.entity.form.GroupSearchForm;
import com.vire.code.scenario.scenario.entity.form.GroupUpdateMemberForm;
import com.vire.code.scenario.scenario.entity.model.Group;
import com.vire.code.scenario.scenario.entity.model.GroupMember;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.vo.GroupListInfoVo;
import com.vire.code.scenario.scenario.mapper.GroupMapper;
import com.vire.code.scenario.scenario.service.IGroupMemberService;
import com.vire.code.scenario.scenario.service.IGroupService;
import com.vire.code.scenario.scenario.service.IRecentAccessScenarioService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @author liaojc
 * @date 2024/8/28 17:53
 */
@Service
@Slf4j
public class GroupServiceImpl extends ServiceImpl<GroupMapper, Group> implements IGroupService {

    private static final String LOCK_KEY_PREFIX = "GROUP_";

    @Autowired
    private IGroupConvert groupConvert;

    @Autowired
    private IScenarioService scenarioService;

    @Autowired
    private IRecentAccessScenarioService recentAccessScenarioService;

    @Autowired
    private IRecycleService recycleService;

    @Autowired
    private IGroupMemberService groupMemberService;
    @Autowired
    private InnerUserFeign innerUserFeign;

    @Override
    public Long saveGroup(Long userId, GroupAddForm req) {
        String lockKey = LOCK_KEY_PREFIX + req.getName();
        AtomicReference<Long> groupId = new AtomicReference<>();
        LockUtils.sync(lockKey, () -> {
            Group group = groupConvert.addToEntity(req, userId);
            checkDuplicate(userId, req.getName(), null, req.getIsCase());
            save(group);
            groupId.set(group.getId());
        });
        return groupId.get();
    }

    /**
     * 想定的项目库，获取当前人的
     * 案列的项目库，获取所有的
     *
     * @param userId
     * @param search
     * @return
     */
    @Override
    public Page<GroupListInfoVo> selectList(Long userId, GroupSearchForm search) {
        // 按名称进行排序
        LambdaQueryWrapper<Group> wrapper = new LambdaQueryWrapper<Group>()
                .eq(Group::getIsDelete, CommonConstants.FALSE)
                .eq(search.getIsCase() != null, Group::getIsCase, search.getIsCase());
        if (search.getIsCase() != null) {
            if (Constants.IS_CASE_YES.equals(search.getIsCase())) {
                // 案例的项目组，逻辑上能被所有用户可见
                // 新手案例名在前, 进阶案例名在后，使用id排序
                wrapper.orderByAsc(Group::getId);
            } else {
                // 想定的项目组，只能被项目组的成员可见
                wrapper.orderByAsc(Group::getName);

                Set<Long> groupIds = groupMemberService.list(new LambdaQueryWrapper<GroupMember>()
                        .select(GroupMember::getGroupId)
                        .eq(GroupMember::getUserId, userId)).stream().map(GroupMember::getGroupId).collect(Collectors.toSet());

                wrapper.and(w -> {
                    w.eq(Group::getCreateBy, userId);

                    // 如果当前用户处于某个项目中，也算在可看见范围
                    if (CollectionUtil.isNotEmpty(groupIds)) {
                        w.or().in(Group::getId, groupIds);
                    }
                });
            }
        } else {
            // 如果没有传类型[案例/想定]，默认处理
            wrapper.and(m -> m.eq(Group::getIsCase, Constants.IS_CASE_YES).or(mm -> mm.eq(Group::getCreateBy, userId)));
        }
        Page data = page(search.page(), wrapper);
        List<Group> records = data.getRecords();
        if (CollectionUtil.isNotEmpty(records)) {
            // 获取用户信息
            Set<Long> userIds = records.stream().map(Group::getCreateBy).collect(Collectors.toSet());
            Map<Long, String> userMap = ResultHandleUtil.handle(() -> {
                return innerUserFeign.userNameMap(new ArrayList<>(userIds));
            }, "获取用户信息");

            // 获取项目下所属想定数量
            List<Long> groupIds = records.stream().map(Group::getId).collect(Collectors.toList());
            List<GroupListInfoVo> tmpData = groupConvert.entityToListInfoList(records);
            Map<Long, Integer> map = countScenarioByGroup(groupIds);

            tmpData.forEach(info -> {
                Integer count = map.get(info.getId());
                if (Objects.nonNull(count)) {
                    info.setCount(count);
                }
                info.setOwnerName(userMap.get(info.getUserId()));
                info.setOwner(userId.equals(info.getUserId()) ? CommonConstants.TRUE : CommonConstants.FALSE);
            });

            if (Constants.IS_CASE_YES.equals(search.getIsCase())) {
                Map<String, Integer> orderMap = new HashMap<>();
                orderMap.put("新手案例", 0);
                orderMap.put("进阶案例", 1);
                orderMap.put("任务级案例", 2);
                orderMap.put("交战级案例", 3);

                tmpData.sort((o1, o2) -> {
                    int oa = orderMap.getOrDefault(o1.getName(), Integer.MAX_VALUE);
                    int ob = orderMap.getOrDefault(o2.getName(), Integer.MAX_VALUE);
                    return Integer.compare(oa, ob);
                });
            }

            data.setRecords(tmpData);
        }
        return data;
    }

    /**
     * 删除项目库及下属所有想定文件
     *
     * @param groupId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long userId, Long groupId, String password) {
        Group group = requireActiveGroup(groupId);
        checkPersonalGroupOperation(group, password);

        Group update = new Group();
        update.setId(groupId);
        update.setIsDelete(CommonConstants.TRUE);
        updateById(update);

        deleteScenariosInGroup(userId, group);
    }

    /**
     * 删除项目库下所有想定场景
     *
     * @param groupId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAllInGroup(Long userId, Long groupId) {
        Group group = getById(groupId);
        if (Objects.isNull(group)) {
            throw new ServiceException("想定或案例库不存在");
        }
        deleteScenariosInGroup(userId, group);
    }

    private void deleteScenariosInGroup(Long userId, Group group) {
        Long groupId = group.getId();
        Integer isCase = group.getIsCase();
        int type;
        if (Constants.IS_CASE_YES.equals(isCase)) {
            type = RecycleEnum.CASE.getCode();
        } else {
            type = RecycleEnum.SCENARIO.getCode();
        }

        LambdaQueryWrapper<Scenario> q = new LambdaQueryWrapper<Scenario>()
                .select(Scenario::getId)
                .eq(Scenario::getGroupId, groupId)
                .eq(Scenario::getIsDelete, CommonConstants.FALSE);
        List<Long> waitToDeleteScenarioIds = scenarioService.list(q).stream().map(Scenario::getId)
                .collect(Collectors.toList());

        if (CollectionUtil.isNotEmpty(waitToDeleteScenarioIds)) {
            Scenario update = new Scenario();
            update.setIsDelete(CommonConstants.TRUE);
            scenarioService.update(update, q);

            // 添加进回收站
            List<RecycleAddForm> forms = waitToDeleteScenarioIds.stream().map(id -> {
                RecycleAddForm form = new RecycleAddForm();
                form.setSourceId(id);
                form.setType(type);
                return form;
            }).collect(Collectors.toList());
            recycleService.addBatch(forms);

            // 删除想定场景的最近记录
            recentAccessScenarioService.deleteScenarioAccess(userId, waitToDeleteScenarioIds);
        }
    }

    @Override
    public void editGroup(GroupEditForm form) {
        Group originGroup = requireActiveGroup(form.getId());
        checkPersonalGroupOperation(originGroup, form.getPassword());

        Long userId = LoginUtil.currentUserId();
        checkDuplicate(userId, form.getName(), form.getId(), originGroup.getIsCase());

        Group group = BeanUtil.copyProperties(form, Group.class);
        if (StringUtils.isBlank(group.getName())) {
            group.setName(null);
        }
        if (group.getName() == null && group.getRemark() == null) {
            log.info("没有更改分组任何内容, id:{}", form.getId());
            return;
        }
        updateById(group);
    }

    private Group requireActiveGroup(Long groupId) {
        if (groupId == null || groupId <= 0) {
            throw new ServiceException("项目库或案例库不存在");
        }
        Group group = getById(groupId);
        if (group == null || CommonConstants.TRUE.equals(group.getIsDelete())) {
            throw new ServiceException("项目库或案例库不存在");
        }
        return group;
    }

    private void checkPersonalGroupOperation(Group group, String password) {
        // 案例库继续沿用现有业务，个人项目的权限和密码判断以数据库记录为准。
        if (Constants.IS_CASE_YES.equals(group.getIsCase())) {
            return;
        }
        Long userId = LoginUtil.currentUserId();
        if (userId == null || userId <= 0 || !Objects.equals(userId, group.getCreateBy())) {
            throw new ServiceException("仅项目拥有者可以操作");
        }
        if ("全部".equals(group.getName()) || "我的项目".equals(group.getName())) {
            throw new ServiceException("默认项目标签不能修改或删除");
        }
        if (StringUtils.isBlank(password)) {
            throw new ServiceException("请输入当前登录用户密码");
        }
        CurrentPasswordVerifyForm form = new CurrentPasswordVerifyForm();
        form.setPassword(password);
        Result<Boolean> result;
        try {
            result = innerUserFeign.verifyCurrentPassword(form);
        } catch (Exception e) {
            // Feign异常可能包含请求内容，不打印异常或密码表单。
            throw new ServiceException("密码校验失败，请稍后重试");
        }
        if (result == null || result.isFail()) {
            throw new ServiceException("密码校验失败，请稍后重试");
        }
        if (!Boolean.TRUE.equals(result.getData())) {
            throw new ServiceException("密码错误");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMembers(GroupUpdateMemberForm updateMemberForm) {
        Long groupId = updateMemberForm.getGroupId();
        List<Long> userIds = updateMemberForm.getUserIds();

        groupMemberService.remove(new LambdaQueryWrapper<GroupMember>().eq(GroupMember::getGroupId, groupId));
        if (CollectionUtil.isNotEmpty(userIds)) {
            List<GroupMember> groupMembers = userIds.stream().map(userId -> {
                GroupMember groupMember = new GroupMember();
                groupMember.setUserId(userId);
                groupMember.setGroupId(groupId);
                return groupMember;
            }).collect(Collectors.toList());
            groupMemberService.saveBatch(groupMembers);
        }
    }

    @Override
    public List<Long> getMembers(Long id) {
        Set<Long> userIdSet = groupMemberService.list(new LambdaQueryWrapper<GroupMember>()
                .eq(GroupMember::getGroupId, id)).stream().map(GroupMember::getUserId).collect(Collectors.toSet());
        return new ArrayList<>(userIdSet);
    }

    /**
     * 计算每个项目库下的想定场景数
     *
     * @param groupIds
     * @return
     */
    private Map<Long, Integer> countScenarioByGroup(List<Long> groupIds) {
        if (CollectionUtil.isNotEmpty(groupIds)) {
            List<GroupScenarioCountDto> data = baseMapper.countScenarioByGroup(groupIds);
            return data.stream().collect(Collectors.toMap(GroupScenarioCountDto::getGroupId, GroupScenarioCountDto::getCount));
        }

        return Collections.emptyMap();
    }

    /**
     * 想定库的判重逻辑
     *
     * @param userId
     * @param groupName
     * @param groupId   为了兼容更新时判重, 暂时无使用
     * @param isCase    是否为案例库
     */
    private void checkDuplicate(Long userId, String groupName, Long groupId, Integer isCase) {
        LambdaQueryWrapper<Group> query = new LambdaQueryWrapper<Group>()
                .eq(Group::getName, groupName)
                .eq(Group::getIsDelete, CommonConstants.FALSE);
        if (isCase == null || isCase.equals(Constants.IS_CASE_NO)) { // 项目库
            query = query.eq(Group::getCreateBy, userId);
            query = query.eq(Group::getIsCase, Constants.IS_CASE_NO);
        } else {
            query = query.eq(Group::getIsCase, Constants.IS_CASE_YES); // 案例库
        }
        if (Objects.nonNull(groupId)) {
            query = query.ne(Group::getId, groupId);
        }

        int count = count(query);
        if (count > 0) {
            if (Constants.IS_CASE_YES.equals(isCase)) {
                throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "案例库名称重复");
            } else {
                throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "项目库名称重复");
            }
        }
    }

}
