package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.scenario.group.ScenarioGroupAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.group.ScenarioGroupEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.group.ScenarioGroupSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGroup;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.group.ScenarioGroupVO;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 想定组服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-09 11:49:15
 */
public interface IScenarioGroupService extends IService<ScenarioGroup> {


    /**
     * 查询想定组列表
     * @param scenarioGroupSearchForm 想定组查询数据
     * @return 想定组列表
     */
    List<ScenarioGroupVO> selectList(ScenarioGroupSearchForm scenarioGroupSearchForm);

    /**
     * 新增想定组
     * @param scenarioGroupAddForm 想定组新增数据
     */
    void create(@Valid ScenarioGroupAddForm scenarioGroupAddForm);

    /**
     * 修改想定组
     * @param scenarioGroupEditForm 想定组编辑数据
     */
    void update(@Valid ScenarioGroupEditForm scenarioGroupEditForm);

    /**
     * 删除想定组
     * @param id 想定组 ID
     */
    void delete(Long id);

    /**
     * 获取默认组
     * @param userId 用户
     * @return 组ID
     */
    Long getDefaultGroup(Long userId);
}