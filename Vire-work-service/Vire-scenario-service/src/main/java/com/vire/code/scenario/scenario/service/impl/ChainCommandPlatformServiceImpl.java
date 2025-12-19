package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.scenario.entity.model.ChainCommandPlatform;

import com.vire.code.scenario.scenario.mapper.ChainCommandPlatformMapper;
import com.vire.code.scenario.scenario.service.IChainCommandPlatformService;
import com.vire.code.scenario.scenario.utils.CollUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 指挥链平台表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 16:04:49
 */
@Service
public class ChainCommandPlatformServiceImpl extends ServiceImpl<ChainCommandPlatformMapper, ChainCommandPlatform> implements IChainCommandPlatformService {

    @Override
    public Map<Long, List<ChainCommandPlatform>> selectChainCommandPlatformMapByScenarioId(Long scenarioId) {
        List<ChainCommandPlatform> chainCommandPlatformList = selectChainCommandPlatformListByScenarioId(scenarioId);

        return CollUtil.isEmpty(chainCommandPlatformList) ?
                Collections.emptyMap() :
                CollUtils.groupBy(chainCommandPlatformList,ChainCommandPlatform::getChainId);
    }

    @Override
    public void saveChainPlatform(Long platformId, Long chainId, Long scenarioId) {
        ChainCommandPlatform chainCommandPlatform = new ChainCommandPlatform();
        chainCommandPlatform.setPlatformId(platformId);
        chainCommandPlatform.setChainId(chainId);
        chainCommandPlatform.setScenarioId(scenarioId);
        save(chainCommandPlatform);
    }

    @Override
    public void deleteChainPlatform(Long platformId, Long chainId, Long scenarioId) {
        LambdaQueryWrapper<ChainCommandPlatform> queryWrapper = Wrappers.lambdaQuery(ChainCommandPlatform.class)
                .eq(ChainCommandPlatform::getPlatformId, platformId)
                .eq(ChainCommandPlatform::getChainId, chainId)
                .eq(ChainCommandPlatform::getScenarioId, scenarioId);
        remove(queryWrapper);
    }

    private List<ChainCommandPlatform> selectChainCommandPlatformListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ChainCommandPlatform> queryWrapper = Wrappers.lambdaQuery(ChainCommandPlatform.class)
                .eq(ChainCommandPlatform::getScenarioId, scenarioId);
        return list(queryWrapper);
    }
}
