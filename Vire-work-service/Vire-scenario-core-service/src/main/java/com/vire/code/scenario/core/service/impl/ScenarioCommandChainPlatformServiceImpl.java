package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChainPlatform;
import com.vire.code.scenario.core.mapper.scenario.ScenarioCommandChainPlatformMapper;
import com.vire.code.scenario.core.service.IScenarioCommandChainPlatformService;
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
public class ScenarioCommandChainPlatformServiceImpl extends ServiceImpl<ScenarioCommandChainPlatformMapper, ScenarioCommandChainPlatform> implements IScenarioCommandChainPlatformService {

    @Override
    public Map<Long, List<ScenarioCommandChainPlatform>> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioCommandChainPlatform> chainCommandPlatformList = selectListByScenarioId(scenarioId);

        return CollUtil.isEmpty(chainCommandPlatformList) ?
                Collections.emptyMap() :
                CollUtils.groupBy(chainCommandPlatformList, ScenarioCommandChainPlatform::getCommandChainId);
    }

    @Override
    public void saveChainPlatform(Long platformId, Long chainId, Long scenarioId) {
        ScenarioCommandChainPlatform chainCommandPlatform = new ScenarioCommandChainPlatform();
        chainCommandPlatform.setPlatformId(platformId);
        chainCommandPlatform.setCommandChainId(chainId);
        chainCommandPlatform.setScenarioId(scenarioId);
        save(chainCommandPlatform);
    }

    @Override
    public void deleteChainPlatform(Long platformId, Long chainId, Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChainPlatform> queryWrapper = Wrappers.lambdaQuery(ScenarioCommandChainPlatform.class)
                .eq(ScenarioCommandChainPlatform::getPlatformId, platformId)
                .eq(ScenarioCommandChainPlatform::getCommandChainId, chainId)
                .eq(ScenarioCommandChainPlatform::getScenarioId, scenarioId);
        remove(queryWrapper);
    }

    @Override
    public List<ScenarioCommandChainPlatform> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChainPlatform> queryWrapper = Wrappers.lambdaQuery(ScenarioCommandChainPlatform.class)
                .eq(ScenarioCommandChainPlatform::getScenarioId, scenarioId);
        return list(queryWrapper);
    }
}
