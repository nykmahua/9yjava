package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.scenario.entity.form.AreaPlanCreateRequest;
import com.vire.code.scenario.scenario.entity.form.AreaPlanModifyRequest;
import com.vire.code.scenario.scenario.entity.form.ZoneAddByGridReq;
import com.vire.code.scenario.scenario.entity.model.AreaPlan;
import com.vire.code.scenario.scenario.entity.vo.AreaPlanVo;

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
     * @param scenarioEditId 想定编辑ID
     * @param addPara 区域数据
     */
    void saveAreaPlan(String scenarioEditId, JsonNode addPara);

    /**
     * 获取全局区域规划数据
     * @param scenarioEditId
     * @return
     */
    JsonNode getGlobalAreaPlan(String scenarioEditId);

    /**
     * 添加区域规划数据-网格
     * @param scenarioEditId 想定编辑 ID
     * @param zoneAddByGridReq 区域数据
     */
    void saveAreaPlanGrid(String scenarioEditId, ZoneAddByGridReq zoneAddByGridReq);
}