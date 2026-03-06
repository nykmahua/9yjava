package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChainPlatform;
import com.vire.code.scenario.core.mapper.scenario.ScenarioCommandChainPlatformMapper;
import com.vire.code.scenario.core.service.IScenarioCommandChainPlatformService;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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

    @Resource
    private ScenarioCache scenarioCache;

    @Override
    public Map<Long, List<ScenarioCommandChainPlatform>> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioCommandChainPlatform> chainCommandPlatformList = selectListByScenarioId(scenarioId);
        return CollUtils.groupBy(chainCommandPlatformList, ScenarioCommandChainPlatform::getCommandChainId);
    }

    @Override
    public void saveChainPlatform(Long commander,Long platformId, Long chainId, Long scenarioId,Long versionId) {
        ScenarioCommandChainPlatform chainCommandPlatform = new ScenarioCommandChainPlatform();
        chainCommandPlatform.setCommander(commander);
        chainCommandPlatform.setPlatformId(platformId);
        chainCommandPlatform.setCommandChainId(chainId);
        chainCommandPlatform.setScenarioId(scenarioId);
        chainCommandPlatform.setVersionId(versionId);
        save(chainCommandPlatform);
    }

    @Override
    public void deleteChainPlatform(Long platformId, Long commandChainId, Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChainPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, commandChainId, platformId);
        remove(queryWrapper);
    }

    @Override
    public List<ScenarioCommandChainPlatform> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChainPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId,null,null);
        return list(queryWrapper);
    }

    @Override
    public void deleteByCommandChainIdAndScenarioId(Long commandChainId, Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChainPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, commandChainId, null);
        remove(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long scenarioId, Long newScenarioId, Long versionId, Long commandChainId, Long newCommandChainId) {
        List<ScenarioCommandChainPlatform> commandChainPlatforms = selectListByScenarioIdAndCommandChainId(scenarioId, commandChainId);
        if (CollUtils.isEmpty(commandChainPlatforms)) {
            return;
        }
        for (ScenarioCommandChainPlatform commandChainPlatform : commandChainPlatforms) {
            commandChainPlatform.reset();
            commandChainPlatform.setScenarioId(scenarioId);
            commandChainPlatform.setVersionId(versionId);
            commandChainPlatform.setCommandChainId(newCommandChainId);
        }
        saveBatch(commandChainPlatforms);
    }

    @Override
    public void deleteOtherCommandChain(List<Long> platformIdList, Long commandChainId,Long scenarioId) {
        LambdaQueryWrapper<ScenarioCommandChainPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, null, null);
        queryWrapper.ne(ScenarioCommandChainPlatform::getCommandChainId,commandChainId)
                .in(ScenarioCommandChainPlatform::getPlatformId,platformIdList);
        remove(queryWrapper);
    }

    private List<ScenarioCommandChainPlatform> selectListByScenarioIdAndCommandChainId(Long scenarioId,Long commandChainId) {
        LambdaQueryWrapper<ScenarioCommandChainPlatform> queryWrapper = buildLambdaQueryWrapper(scenarioId, commandChainId, null);
        return list(queryWrapper);
    }

    public LambdaQueryWrapper<ScenarioCommandChainPlatform> buildLambdaQueryWrapper(Long scenarioId,Long commandChainId,Long platformId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioCommandChainPlatform.class)
                .eq(ScenarioCommandChainPlatform::getScenarioId, scenarioId)
                .eq(ScenarioCommandChainPlatform::getVersionId,versionId)
                .eq(ObjectUtil.isNotNull(commandChainId),ScenarioCommandChainPlatform::getCommandChainId,commandChainId)
                .eq(ObjectUtil.isNotNull(platformId),ScenarioCommandChainPlatform::getPlatformId,platformId);
    }
}
