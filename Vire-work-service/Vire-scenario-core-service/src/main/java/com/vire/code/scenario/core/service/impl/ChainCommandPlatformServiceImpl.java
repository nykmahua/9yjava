package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.model.scenario.ChainCommandPlatform;
import com.vire.code.scenario.core.mapper.scenario.ChainCommandPlatformMapper;
import com.vire.code.scenario.core.service.IChainCommandPlatformService;
import com.vire.code.scenario.core.utils.CollUtils;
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
        List<ChainCommandPlatform> chainCommandPlatformList = selectListByScenarioId(scenarioId);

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

    @Override
    public List<ChainCommandPlatform> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ChainCommandPlatform> queryWrapper = Wrappers.lambdaQuery(ChainCommandPlatform.class)
                .eq(ChainCommandPlatform::getScenarioId, scenarioId);
        return list(queryWrapper);
    }
}
