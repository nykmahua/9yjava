package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordGroupAddForm;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordGroupEditForm;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordGroupSearchForm;
import com.vire.code.scenario.scenario.entity.model.ReplayRecordGroup;
import com.vire.code.scenario.scenario.entity.vo.ReplayRecordGroupListInfoVo;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/30 13:53
 */
public interface IReplayRecordGroupService extends IService<ReplayRecordGroup> {

    void saveGroup(ReplayRecordGroupAddForm form);

    void editGroup(ReplayRecordGroupEditForm form);

    List<ReplayRecordGroupListInfoVo> selectList(ReplayRecordGroupSearchForm form);

    void deleteById(Long groupId);
}
