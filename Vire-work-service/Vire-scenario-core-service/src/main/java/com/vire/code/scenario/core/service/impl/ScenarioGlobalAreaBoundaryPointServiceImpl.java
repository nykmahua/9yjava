package com.vire.code.scenario.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalAreaBoundaryPoint;
import com.vire.code.scenario.core.mapper.scenario.ScenarioGlobalAreaBoundaryPointMapper;
import com.vire.code.scenario.core.service.IScenarioGlobalAreaBoundaryPointService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 全局区域边界点表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@Service
public class ScenarioGlobalAreaBoundaryPointServiceImpl extends ServiceImpl<ScenarioGlobalAreaBoundaryPointMapper, ScenarioGlobalAreaBoundaryPoint> implements IScenarioGlobalAreaBoundaryPointService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(List<ScenarioGlobalAreaBoundaryPoint> points, Long globalAreaPlanId) {
        delete(globalAreaPlanId);
        saveBatch(points);
    }

    @Override
    public void delete(Long globalAreaPlanId) {
        LambdaQueryWrapper<ScenarioGlobalAreaBoundaryPoint> queryWrapper = Wrappers.lambdaQuery(ScenarioGlobalAreaBoundaryPoint.class)
                .eq(ScenarioGlobalAreaBoundaryPoint::getAreaPlanId, globalAreaPlanId);
        remove(queryWrapper);
    }

    @Override
    public Map<Long, List<ScenarioGlobalAreaBoundaryPoint>> selectMap() {
        List<ScenarioGlobalAreaBoundaryPoint> list = list();
        return CollUtils.groupBy(list,ScenarioGlobalAreaBoundaryPoint::getAreaPlanId);
    }
}
