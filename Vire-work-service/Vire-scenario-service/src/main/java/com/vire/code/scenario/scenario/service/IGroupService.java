package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.GroupAddForm;
import com.vire.code.scenario.scenario.entity.form.GroupEditForm;
import com.vire.code.scenario.scenario.entity.form.GroupSearchForm;
import com.vire.code.scenario.scenario.entity.form.GroupUpdateMemberForm;
import com.vire.code.scenario.scenario.entity.model.Group;
import com.vire.code.scenario.scenario.entity.vo.GroupListInfoVo;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 17:52
 */
public interface IGroupService extends IService<Group> {

    /**
     * 添加想定组
     *
     * @param userId
     * @param req
     */
    Long saveGroup(Long userId, GroupAddForm req);

    /**
     * 想定组列表
     *
     * @param search
     * @return
     */
    Page<GroupListInfoVo> selectList(Long userId, GroupSearchForm search);

    /**
     * 删除整个项目
     *
     * @param groupId
     */
    void deleteById(Long userId, Long groupId, String password);

    /**
     * 删除项目组下所有想定
     *
     * @param userId  用户ID
     * @param groupId 项目库ID
     */
    void deleteAllInGroup(Long userId, Long groupId);

    /**
     * 修改分组
     */
    void editGroup(GroupEditForm form);

    void updateMembers(GroupUpdateMemberForm updateMemberForm);

    /**
     *
     * @param id 项目ID
     * @return
     */
    List<Long> getMembers(Long id);
}
