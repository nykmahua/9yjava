package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LockUtils;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordDeleteForm;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordGroupAddForm;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordGroupEditForm;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordGroupSearchForm;
import com.vire.code.scenario.scenario.entity.model.ReplayRecordGroup;
import com.vire.code.scenario.scenario.entity.vo.ReplayRecordGroupListInfoVo;
import com.vire.code.scenario.scenario.mapper.ReplayRecordGroupMapper;
import com.vire.code.scenario.scenario.service.IReplayRecordGroupService;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/30 13:53
 */
@Service
public class ReplayRecordGroupServiceImpl extends ServiceImpl<ReplayRecordGroupMapper, ReplayRecordGroup> implements IReplayRecordGroupService {

    private static final String LOCK_KEY_PREFIX = "REPLAY_RECORD_GROUP_";

    @Autowired
    private IReplayRecordService replayRecordService;

    @Override
    public void saveGroup(ReplayRecordGroupAddForm form) {
        String lockKey = LOCK_KEY_PREFIX + form.getName();
        LockUtils.sync(lockKey, () -> {
            ReplayRecordGroup replayRecordGroup = BeanUtil.copyProperties(form, ReplayRecordGroup.class);
            checkDuplicate(form.getName(), null);
            save(replayRecordGroup);
        });
    }

    @Override
    public void editGroup(ReplayRecordGroupEditForm form) {
        String lockKey = LOCK_KEY_PREFIX + form.getName();
        LockUtils.sync(lockKey, () -> {
            ReplayRecordGroup replayRecordGroup = BeanUtil.copyProperties(form, ReplayRecordGroup.class);
            checkDuplicate(form.getName(), form.getId());
            updateById(replayRecordGroup);
        });
    }


    @Override
    public List<ReplayRecordGroupListInfoVo> selectList(ReplayRecordGroupSearchForm form) {
        // 按名称进行排序
        LambdaQueryWrapper<ReplayRecordGroup> wrapper = new LambdaQueryWrapper<ReplayRecordGroup>()
                .eq(ReplayRecordGroup::getIsDeleted, CommonConstants.FALSE)
                .orderByDesc(ReplayRecordGroup::getCreatedTime, ReplayRecordGroup::getId);
        return list(wrapper).stream().map(a -> BeanUtil.copyProperties(a, ReplayRecordGroupListInfoVo.class)).collect(Collectors.toList());
    }

    private void checkDuplicate(String groupName, Long groupId) {
        LambdaQueryWrapper<ReplayRecordGroup> query = new LambdaQueryWrapper<ReplayRecordGroup>()
                .eq(ReplayRecordGroup::getName, groupName)
                .eq(ReplayRecordGroup::getIsDeleted, CommonConstants.FALSE);
        if (Objects.nonNull(groupId)) {
            query.ne(ReplayRecordGroup::getId, groupId);
        }

        int count = count(query);
        if (count > 0) {
            throw new ServiceException(SystemErrorType.SYSTEM_ERROR, "分组名称重复");
        }
    }

    @Override
    public void deleteById(Long groupId) {
        ReplayRecordGroup update = new ReplayRecordGroup();
        update.setId(groupId);
        update.setIsDeleted(CommonConstants.TRUE);
        updateById(update);

        ReplayRecordDeleteForm form = new ReplayRecordDeleteForm();
        form.setSourceId(null);
        form.setGroupId(groupId);
        replayRecordService.deleteAll(form, LoginUtil.currentUserId());
    }
}
