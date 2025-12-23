package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioZoneAddGridForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaPlan;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;

import java.util.List;

/**
 * <p>
 * 区域规划表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:06
 */
public interface IScenarioAreaPlanService extends IService<ScenarioAreaPlan> {


    /**
     * 添加区域规划数据
     * @param areaPlanAddForm 区域规划数据
     */
    void saveAreaPlan(ScenarioAreaPlanAddForm areaPlanAddForm);

    /**
     * 获取全局区域规划数据
     * @param scenarioId 想定 ID
     * @return
     */
    List<ScenarioAreaPlanVO> getGlobalAreaPlan(Long scenarioId);

    /**
     * 添加区域规划数据-网格
     * @param zoneAddGridForm 区域数据
     */
    void saveAreaPlanGrid(ScenarioZoneAddGridForm zoneAddGridForm);

    /**
     * 根据想定 ID 查询区域规划
     * @param scenarioId 想定 ID
     * @return
     */
    List<ScenarioAreaPlan> selectListByScenarioId(Long scenarioId);
}