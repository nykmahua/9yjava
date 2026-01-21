package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanAddGridForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanEditForm;
import com.vire.code.scenario.core.entity.form.scenario.global.area.ScenarioGlobalAreaPlanSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalAreaPlan;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;

import java.util.List;

/**
 * <p>
 * 全局区域规划表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
public interface IScenarioGlobalAreaPlanService extends IService<ScenarioGlobalAreaPlan> {


    /**
     * 获取全局区域列表
     * @param scenarioGlobalAreaPlanSearchForm 查询条件
     * @return 全局区域数据
     */
    List<ScenarioAreaPlanVO> list(ScenarioGlobalAreaPlanSearchForm scenarioGlobalAreaPlanSearchForm);

    /**
     * 新增全局区域
     * @param scenarioGlobalAreaPlanAddForm 新增全局区域数据
     */
    void create(ScenarioGlobalAreaPlanAddForm scenarioGlobalAreaPlanAddForm);

    /**
     * 新增全局区域-网格
     * @param zoneAddGridForm 新增全局区域-网格数据
     */
    void saveAreaPlanGrid(ScenarioGlobalAreaPlanAddGridForm zoneAddGridForm);

    /**
     * 编辑全局区域数据
     * @param areaPlanEditForm 编辑全局区域数据
     */
    void update(ScenarioGlobalAreaPlanEditForm areaPlanEditForm);

    /**
     * 删除全局区域数据
     * @param id ID
     */
    void delete(Long id);


}