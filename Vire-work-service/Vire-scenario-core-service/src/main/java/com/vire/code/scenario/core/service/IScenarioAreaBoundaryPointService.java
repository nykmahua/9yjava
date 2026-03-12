package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;
import com.vire.code.scenario.core.entity.vo.scenario.Point;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 区域边界点表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:05
 */
public interface IScenarioAreaBoundaryPointService extends IService<ScenarioAreaBoundaryPoint> {

    /**
     * 根据想定 ID 查询区域边界点数据
     * @param scenarioId 想定ID
     * @return 区域边界点 Map。 key : 区域规划ID，value：边界点数据
     */
    Map<Long, List<ScenarioAreaBoundaryPoint>> selectMapByScenarioId(Long scenarioId);

    /**
     * 删除区域边界点数据，根据区域规划ID
     * @param scenarioId 想定 ID
     * @param id 区域规划ID
     */
    void removeByAreaPlanId(Long scenarioId,Long id);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     * @param areaPlanId 区域规划 ID
     * @param newAreaPlanId 新区域规划 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId, Long areaPlanId, Long newAreaPlanId);

    /**
     * 修改区域边界点数据
     * @param points 边界点数据
     * @param scenarioId 想定 ID
     * @param areaPlanId 区域规划 ID
     */
    void update(List<ScenarioAreaBoundaryPoint> points,Long scenarioId,Long areaPlanId);

    /**
     * 保存边界点
     * @param boundaryPoint 边界点数据
     * @param areaPlanId 区域规划 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void saveBoundaryPoint(List<Point> boundaryPoint, Long areaPlanId, Long scenarioId, Long versionId);
}
