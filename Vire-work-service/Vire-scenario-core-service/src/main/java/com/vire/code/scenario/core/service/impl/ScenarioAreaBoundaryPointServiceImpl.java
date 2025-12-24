package com.vire.code.scenario.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;
import com.vire.code.scenario.core.mapper.scenario.ScenarioAreaBoundaryPointMapper;
import com.vire.code.scenario.core.service.IScenarioAreaBoundaryPointService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 区域边界点表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:05
 */
@Service
public class ScenarioAreaBoundaryPointServiceImpl extends ServiceImpl<ScenarioAreaBoundaryPointMapper, ScenarioAreaBoundaryPoint> implements IScenarioAreaBoundaryPointService {

    @Resource
    private ScenarioCache scenarioCache;


    @Override
    public Map<Long, List<ScenarioAreaBoundaryPoint>> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioAreaBoundaryPoint> boundaryPointList = selectListByScenarioId(scenarioId);
        return CollUtils.groupBy(boundaryPointList, ScenarioAreaBoundaryPoint::getAreaPlanId);
    }

    private List<ScenarioAreaBoundaryPoint> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioAreaBoundaryPoint> queryWrapper = buildLambdaQueryWrapper(scenarioId);
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioAreaBoundaryPoint> buildLambdaQueryWrapper(Long scenarioId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioAreaBoundaryPoint.class)
                .eq(ScenarioAreaBoundaryPoint::getScenarioId, scenarioId)
                .eq(ScenarioAreaBoundaryPoint::getVersionId,versionId);
    }
}
