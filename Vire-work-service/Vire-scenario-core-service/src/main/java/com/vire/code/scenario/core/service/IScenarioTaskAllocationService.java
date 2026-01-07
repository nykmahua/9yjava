package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.task.*;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioTaskAllocation;
import com.vire.code.scenario.core.entity.vo.scenario.task.ScenarioTaskAllocationInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.task.ScenarioTaskAllocationVO;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 想定任务分配表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-30 11:37:48
 */
public interface IScenarioTaskAllocationService extends IService<ScenarioTaskAllocation> {

    /**
     * 新增任务分配
     * @param scenarioTaskAllocationAddForm 任务分配数据
     */
    void create(ScenarioTaskAllocationAddForm scenarioTaskAllocationAddForm);

    /**
     * 查询任务分配列表
     * @param scenarioTaskAllocationSearchForm 查询数据
     * @return map  key : 平台名称； value : 行为数据
     */
    Map<String, List<ScenarioTaskAllocationVO>> selectList(ScenarioTaskAllocationSearchForm scenarioTaskAllocationSearchForm);

    /**
     * 修改任务分配
     * @param scenarioTaskAllocationEditForm 任务分配数据
     */
    void update(ScenarioTaskAllocationEditForm scenarioTaskAllocationEditForm);

    /**
     * 删除任务分配
     * @param scenarioTaskAllocationDeleteForm 删除任务分配数据
     */
    void delete(ScenarioTaskAllocationDeleteForm scenarioTaskAllocationDeleteForm);

    /**
     * 获取任务分配详情
     * @param scenarioTaskAllocationInfoForm 任务分配查询数据
     * @return 任务分配详情
     */
    ScenarioTaskAllocationInfoVO getInfo(ScenarioTaskAllocationInfoForm scenarioTaskAllocationInfoForm);

    /**
     * 查询任务分配数据
     * @param scenarioId 想定 ID
     * @return 任务分配列表
     */
    List<ScenarioTaskAllocation> selectListByScenarioId(Long scenarioId);
}