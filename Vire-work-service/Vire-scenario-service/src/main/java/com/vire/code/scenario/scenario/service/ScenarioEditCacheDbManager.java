package com.vire.code.scenario.scenario.service;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vire.code.scenario.config.LocalInfoUtil;
import com.vire.code.scenario.scenario.entity.model.ScenarioEditCache;
import com.vire.code.scenario.scenario.mapper.ScenarioEditCacheMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ScenarioEditCacheDbManager {

    @Autowired
    private NacosDiscoveryProperties discoveryProperties;

    @Autowired
    private ScenarioEditCacheMapper scenarioEditCacheMapper;

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private LocalInfoUtil localInfoUtil;

    public void clearUnAvailableRecord() {
        String serviceName = discoveryProperties.getService();
        List<ServiceInstance> currentServerAllInstances = discoveryClient.getInstances(serviceName);
        if (CollectionUtil.isNotEmpty(currentServerAllInstances)) {
            List<String> uniqueIds = currentServerAllInstances.stream().map(a -> LocalInfoUtil.LocalServerInfo.plain(a.getHost(), a.getPort())).collect(Collectors.toList());
            scenarioEditCacheMapper.delete(new LambdaQueryWrapper<ScenarioEditCache>().notIn(ScenarioEditCache::getServerUnique, uniqueIds));
        }
    }

    /**
     * 清除当前服务的记录
     */
    public void clearCurrentUnAvailableRecord() {
        List<String> uniqueIds = Collections.singletonList(localInfoUtil.localServerUnique());
        scenarioEditCacheMapper.delete(new LambdaQueryWrapper<ScenarioEditCache>().in(ScenarioEditCache::getServerUnique, uniqueIds));
    }

    public ScenarioEditCache getByScenarioId(Long scenarioId) {
        clearUnAvailableRecord();
        return scenarioEditCacheMapper.selectById(scenarioId);
    }

    public void deleteById(Long scenarioId) {
        scenarioEditCacheMapper.deleteById(scenarioId);
    }

    public void save(ScenarioEditCache scenarioEditCache) {
        scenarioEditCache.setServerUnique(localInfoUtil.localServerUnique());
        Long scenarioId = scenarioEditCache.getScenarioId();
        if (Objects.isNull(getByScenarioId(scenarioId))) {
            scenarioEditCacheMapper.insert(scenarioEditCache);
        } else {
            scenarioEditCacheMapper.updateById(scenarioEditCache);
        }
    }
}
