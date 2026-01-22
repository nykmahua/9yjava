package com.vire.code.asset.center.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.asset.center.entity.model.RouteLibraryWayPoint;
import com.vire.code.asset.center.mapper.RouteLibraryWayPointMapper;
import com.vire.code.asset.center.service.IRouteLibraryWayPointService;
import com.vire.code.base.utils.CollUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 全局路径规划航点表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@Service
public class RouteLibraryWayPointServiceImpl extends ServiceImpl<RouteLibraryWayPointMapper, RouteLibraryWayPoint> implements IRouteLibraryWayPointService {


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(List<RouteLibraryWayPoint> routeWayPoints, Long id) {
        delete(id);
        saveBatch(routeWayPoints);
    }

    @Override
    public void delete(Long id) {
        LambdaQueryWrapper<RouteLibraryWayPoint> queryWrapper = Wrappers.lambdaQuery(RouteLibraryWayPoint.class)
                .eq(RouteLibraryWayPoint::getRoutePlanId, id);
        remove(queryWrapper);
    }

    @Override
    public Map<Long, List<RouteLibraryWayPoint>> selectMap() {
        List<RouteLibraryWayPoint> list = list();
        return CollUtils.groupBy(list,RouteLibraryWayPoint::getRoutePlanId);
    }
}
