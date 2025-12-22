package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.core.entity.form.scenario.area.AreaPlanAddForm;
import com.vire.code.scenario.core.entity.form.scenario.area.ZoneAddGridForm;
import com.vire.code.scenario.core.entity.model.scenario.AreaPlan;
import com.vire.code.scenario.core.entity.vo.scenario.area.AreaPlanVO;

import java.util.List;

/**
 * <p>
 * 区域规划表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:06
 */
public interface IAreaPlanService extends IService<AreaPlan> {


    /**
     * 添加区域规划数据
     * @param areaPlanAddForm 区域规划数据
     */
    void saveAreaPlan(AreaPlanAddForm areaPlanAddForm);

    /**
     * 获取全局区域规划数据
     * @param scenarioId 想定 ID
     * @return
     */
    List<AreaPlanVO> getGlobalAreaPlan(Long scenarioId);

    /**
     * 添加区域规划数据-网格
     * @param zoneAddGridForm 区域数据
     */
    void saveAreaPlanGrid(ZoneAddGridForm zoneAddGridForm);

    /**
     * 根据想定 ID 查询区域规划
     * @param scenarioId 想定 ID
     * @return
     */
    List<AreaPlan> selectListByScenarioId(Long scenarioId);
}