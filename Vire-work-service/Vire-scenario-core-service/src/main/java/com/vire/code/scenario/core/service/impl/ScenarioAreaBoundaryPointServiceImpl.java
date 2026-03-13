package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;
import com.vire.code.scenario.core.entity.vo.scenario.Point;
import com.vire.code.scenario.core.mapper.scenario.ScenarioAreaBoundaryPointMapper;
import com.vire.code.scenario.core.service.IScenarioAreaBoundaryPointService;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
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

    @Override
    public void removeByAreaPlanId(Long scenarioId,Long id) {
        LambdaQueryWrapper<ScenarioAreaBoundaryPoint> queryWrapper = buildLambdaQueryWrapper(scenarioId, id);
        remove(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long scenarioId, Long newScenarioId, Long versionId, Long areaPlanId, Long newAreaPlanId) {
        List<ScenarioAreaBoundaryPoint> scenarioAreaBoundaryPoints = selectListByScenarioIdAndAreaPlanId(scenarioId,areaPlanId);
        if (CollUtils.isEmpty(scenarioAreaBoundaryPoints)) {
            return;
        }
        for (ScenarioAreaBoundaryPoint scenarioAreaBoundaryPoint : scenarioAreaBoundaryPoints) {
            scenarioAreaBoundaryPoint.reset();
            scenarioAreaBoundaryPoint.setScenarioId(newScenarioId);
            scenarioAreaBoundaryPoint.setVersionId(versionId);
            scenarioAreaBoundaryPoint.setAreaPlanId(newAreaPlanId);
        }
        saveBatch(scenarioAreaBoundaryPoints);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(List<ScenarioAreaBoundaryPoint> points,Long scenarioId,Long areaPlanId) {
        removeByAreaPlanId(scenarioId,areaPlanId);
        saveBatch(points);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBoundaryPoint(List<Point> boundaryPoint, Long areaPlanId, Long scenarioId, Long versionId) {
        if (CollUtils.isEmpty(boundaryPoint)) {
            return;
        }
        List<ScenarioAreaBoundaryPoint> scenarioAreaBoundaryPoints = new ArrayList<>();
        for (Point point : boundaryPoint) {
            ScenarioAreaBoundaryPoint areaBoundaryPoint = BeanUtil.toBean(point, ScenarioAreaBoundaryPoint.class);
            areaBoundaryPoint.setScenarioId(scenarioId);
            areaBoundaryPoint.setVersionId(versionId);
            areaBoundaryPoint.setAreaPlanId(areaPlanId);
            scenarioAreaBoundaryPoints.add(areaBoundaryPoint);
        }
        saveBatch(scenarioAreaBoundaryPoints);
    }

    private List<ScenarioAreaBoundaryPoint> selectListByScenarioIdAndAreaPlanId(Long scenarioId, Long areaPlanId) {
        LambdaQueryWrapper<ScenarioAreaBoundaryPoint> queryWrapper = buildLambdaQueryWrapper(scenarioId, areaPlanId);
        return list(queryWrapper);
    }

    private List<ScenarioAreaBoundaryPoint> selectListByScenarioId(Long scenarioId) {
        return selectListByScenarioIdAndAreaPlanId(scenarioId,null);
    }

    private LambdaQueryWrapper<ScenarioAreaBoundaryPoint> buildLambdaQueryWrapper(Long scenarioId,Long areaPlanId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioAreaBoundaryPoint.class)
                .eq(ScenarioAreaBoundaryPoint::getScenarioId, scenarioId)
                .eq(ScenarioAreaBoundaryPoint::getVersionId,versionId)
                .eq(ObjectUtil.isNotNull(areaPlanId),ScenarioAreaBoundaryPoint::getAreaPlanId,areaPlanId);
    }
}
