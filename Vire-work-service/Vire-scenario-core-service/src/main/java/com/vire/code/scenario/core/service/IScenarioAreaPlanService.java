package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.area.*;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaPlan;
import com.vire.code.scenario.core.entity.vo.scenario.Point;
import com.vire.code.scenario.core.entity.vo.scenario.area.ScenarioAreaPlanVO;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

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

    /**
     * 编辑区域规划
     * @param areaPlanEditForm 编辑数据
     */
    void update(ScenarioAreaPlanEditForm areaPlanEditForm);

    /**
     * 转换为区域数据
     * @param areaPlanAddForm 添加数据
     * @return 区域
     */
    ScenarioAreaPlan convertAreaPlan(ScenarioAreaPlanAddForm areaPlanAddForm);

    /**
     * 转换区域边界点数据
     * @param pointLists 点位信息
     * @param scenarioId 想定 ID
     * @param areaPlanId 区域规划 ID
     * @param versionId 版本 ID
     * @return 边界点
     */
    List<ScenarioAreaBoundaryPoint> convertAreaBoundaryPoint(List<Point> pointLists, Long scenarioId, Long areaPlanId, Long versionId);

    /**
     * 构建区域规划网格数据
     * @param zoneAddGridForm 区域规划网格数据
     * @param versionId 版本 ID
     * @return 区域规划网格数据
     */
    ScenarioAreaPlan buildAreaPlanGrid(ScenarioAreaPlanAddGridForm zoneAddGridForm, Long versionId);

    /**
     * 转换为 VO 对象
     * @param areaPlanList 区域规划列表数据
     * @param areaBoundaryPointMap 边界点 Map
     * @return VO 对象
     */
    List<ScenarioAreaPlanVO> convertScenarioAreaPlanVO(List<ScenarioAreaPlan> areaPlanList, Map<Long, List<ScenarioAreaBoundaryPoint>> areaBoundaryPointMap);

    /**
     * 保存区域规划
     * @param areaList 区域数据
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void saveAreaPlan(List<GenerateScenarioSaveRequest.AreaModel> areaList, Long scenarioId, Long versionId);
}
