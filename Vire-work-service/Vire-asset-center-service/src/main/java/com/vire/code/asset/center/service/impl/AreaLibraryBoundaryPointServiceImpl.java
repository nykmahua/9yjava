package com.vire.code.asset.center.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.asset.center.entity.model.AreaLibraryBoundaryPoint;
import com.vire.code.asset.center.mapper.AreaLibraryBoundaryPointMapper;
import com.vire.code.asset.center.service.IAreaLibraryBoundaryPointService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class AreaLibraryBoundaryPointServiceImpl extends ServiceImpl<AreaLibraryBoundaryPointMapper, AreaLibraryBoundaryPoint> implements IAreaLibraryBoundaryPointService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(List<AreaLibraryBoundaryPoint> points, Long globalAreaPlanId) {
        delete(globalAreaPlanId);
        saveBatch(points);
    }

    @Override
    public void delete(Long globalAreaPlanId) {
        LambdaQueryWrapper<AreaLibraryBoundaryPoint> queryWrapper = Wrappers.lambdaQuery(AreaLibraryBoundaryPoint.class)
                .eq(AreaLibraryBoundaryPoint::getAreaPlanId, globalAreaPlanId);
        remove(queryWrapper);
    }

    @Override
    public Map<Long, List<AreaLibraryBoundaryPoint>> selectMap() {
        List<AreaLibraryBoundaryPoint> list = list();
        return CollUtils.groupBy(list,AreaLibraryBoundaryPoint::getAreaPlanId);
    }
}
