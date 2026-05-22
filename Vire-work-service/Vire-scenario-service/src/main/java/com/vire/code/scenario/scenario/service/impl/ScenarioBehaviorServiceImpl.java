package com.vire.code.scenario.scenario.service.impl;


import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.model.ScenarioBehavior;
import com.vire.code.scenario.scenario.mapper.ScenarioBehaviorMapper;
import com.vire.code.scenario.scenario.service.IScenarioBehaviorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 想定行为树数据服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-05-22 16:49:20
 */
@Service
public class ScenarioBehaviorServiceImpl extends ServiceImpl<ScenarioBehaviorMapper, ScenarioBehavior> implements IScenarioBehaviorService {


    @Override
    public ScenarioBehavior getScenarioBehavior(Long scenarioId, String platformName, String processName) {
        ScenarioBehavior scenarioBehavior = doGetScenarioBehavior(scenarioId, platformName, processName);
        if (ObjectUtil.isNull(scenarioBehavior)) {
            throw new ServiceException("该行为数据为空");
        }
        return scenarioBehavior;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateScenarioBehavior(Long scenarioId, String platformName, String processName, String behaviorJSON, Long startTime, Long endTime) {
        ScenarioBehavior scenarioBehavior = doGetScenarioBehavior(scenarioId, platformName, processName);
        if (ObjectUtil.isNull(scenarioBehavior)) {
            scenarioBehavior = new ScenarioBehavior();
            scenarioBehavior.setScenarioId(scenarioId);
            scenarioBehavior.setBehaviorJson(behaviorJSON);
            scenarioBehavior.setStartTime(startTime.toString());
            scenarioBehavior.setEndTime(endTime.toString());
            scenarioBehavior.setPlatformName(platformName);
            scenarioBehavior.setProcessName(processName);
        }
        saveOrUpdate(scenarioBehavior);
    }

    public ScenarioBehavior doGetScenarioBehavior(Long scenarioId,String platformName,String processName) {
        LambdaQueryWrapper<ScenarioBehavior> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformName, processName);
        return getOne(queryWrapper);
    }

    public LambdaQueryWrapper<ScenarioBehavior> buildLambdaQueryWrapper(Long scenarioId, String platformName, String processName) {
        return Wrappers.lambdaQuery(ScenarioBehavior.class)
                .eq(ScenarioBehavior::getScenarioId, scenarioId)
                .eq(ScenarioBehavior::getPlatformName, platformName)
                .eq(ScenarioBehavior::getProcessName, processName);
    }
}
