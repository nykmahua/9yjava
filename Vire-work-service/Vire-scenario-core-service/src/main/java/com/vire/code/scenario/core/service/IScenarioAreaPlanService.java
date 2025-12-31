package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddGridForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaPlan;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;

import javax.validation.Valid;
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
     * @param scenarioAreaPlanSearchForm 查询数据
     * @return
     */
    List<ScenarioAreaPlanVO> getGlobalAreaPlan(ScenarioAreaPlanSearchForm scenarioAreaPlanSearchForm);

    /**
     * 添加区域规划数据-网格
     * @param zoneAddGridForm 区域数据
     */
    void saveAreaPlanGrid(ScenarioAreaPlanAddGridForm zoneAddGridForm);

    /**
     * 根据想定 ID 查询区域规划
     * @param scenarioId 想定 ID
     * @return
     */
    List<ScenarioAreaPlan> selectListByScenarioId(Long scenarioId);

    /**
     * 删除区域规划
     * @param areaPlanDeleteForm 删除数据
     */
    void delete(ScenarioAreaPlanDeleteForm areaPlanDeleteForm);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId);
}