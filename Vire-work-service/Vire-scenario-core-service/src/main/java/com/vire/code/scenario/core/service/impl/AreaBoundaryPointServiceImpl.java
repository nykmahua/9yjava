package com.vire.code.scenario.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.model.scenario.AreaBoundaryPoint;
import com.vire.code.scenario.core.mapper.scenario.AreaBoundaryPointMapper;
import com.vire.code.scenario.core.service.IAreaBoundaryPointService;
import com.vire.code.scenario.core.utils.CollUtils;
import org.springframework.stereotype.Service;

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
public class AreaBoundaryPointServiceImpl extends ServiceImpl<AreaBoundaryPointMapper, AreaBoundaryPoint> implements IAreaBoundaryPointService {


    @Override
    public Map<Long, List<AreaBoundaryPoint>> selectMapByScenarioId(Long scenarioId) {
        List<AreaBoundaryPoint> boundaryPointList = selectListByScenarioId(scenarioId);
        return CollUtils.groupBy(boundaryPointList,AreaBoundaryPoint::getAreaPlanId);
    }

    private List<AreaBoundaryPoint> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<AreaBoundaryPoint> queryWrapper = Wrappers.lambdaQuery(AreaBoundaryPoint.class)
                .eq(AreaBoundaryPoint::getScenarioId, scenarioId);
        return list(queryWrapper);
    }
}
