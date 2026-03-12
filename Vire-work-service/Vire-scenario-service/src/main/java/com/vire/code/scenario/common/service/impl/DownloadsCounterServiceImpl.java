package com.vire.code.scenario.common.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.common.entity.model.DownloadsCounter;
import com.vire.code.scenario.common.mapper.DownloadsCounterMapper;
import com.vire.code.scenario.common.service.IDownloadsCounterService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class DownloadsCounterServiceImpl extends ServiceImpl<DownloadsCounterMapper, DownloadsCounter>
        implements IDownloadsCounterService {

    @Override
    public int getDownloads(int type, Long businessId) {
        Map<Long, Integer> downloadsMap = getDownloads(type, Collections.singletonList(businessId));
        return downloadsMap.getOrDefault(businessId, 0);
    }

    @Override
    public Map<Long, Integer> getDownloads(int type, List<Long> businessIds) {
        if (businessIds == null || businessIds.isEmpty()) {
            return Collections.emptyMap();
        }

        List<DownloadsCounter> counters = baseMapper.selectList(Wrappers.<DownloadsCounter>lambdaQuery()
                .eq(DownloadsCounter::getType, type)
                .in(DownloadsCounter::getBusinessId, businessIds)
        );

        Map<Long, Integer> countMap = new HashMap<>();
        for (DownloadsCounter counter : counters) {
            countMap.put(counter.getBusinessId(), counter.getCount());
        }

        return countMap;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void increase(int type, long businessId) {
        DownloadsCounter counter = baseMapper.selectOne(Wrappers.<DownloadsCounter>lambdaQuery()
                .eq(DownloadsCounter::getType, type)
                .eq(DownloadsCounter::getBusinessId, businessId));
        if (counter == null) {
            counter = new DownloadsCounter();
            counter.setType(type);
            counter.setBusinessId(businessId);
            counter.setCount(1);
            baseMapper.insert(counter);
        } else {
            counter.setCount(counter.getCount() + 1);
            baseMapper.updateById(counter);
        }
    }

}




