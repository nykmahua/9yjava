package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioSyncMinio;
import com.vire.code.scenario.core.mapper.scenario.ScenarioSyncMinioMapper;
import com.vire.code.scenario.core.service.IScenarioSyncMinioService;
import com.vire.code.scenario.core.utils.scripts.GenerateScriptUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 想定同步minio表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-20 14:59:28
 */
@Service
@Slf4j
public class ScenarioSyncMinioServiceImpl extends ServiceImpl<ScenarioSyncMinioMapper, ScenarioSyncMinio> implements IScenarioSyncMinioService {

    @Resource
    private GenerateScriptUtils generateScriptUtils;


    @Override
    public void sync(Long scenarioId,String localPath,String startUpFile) {
        ScenarioSyncMinio scenarioSyncMinio = getByScenarioId(scenarioId);
        if (ObjectUtil.isNull(scenarioSyncMinio)) {
            log.info("当前想定未修改数据:{},跳过",scenarioId);
            return;
        }
        if (CommConstants.SYNC.equals(scenarioSyncMinio.getIsSync())) {
            log.info("当前想定:{}已同步,跳过",scenarioId);
            return;
        }
        generateScriptUtils.generateScenarioScript(scenarioId,localPath,startUpFile);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editSync(Long scenarioId, Integer isSync) {
        ScenarioSyncMinio scenarioSyncMinio = getByScenarioId(scenarioId);
        if (ObjectUtil.isNull(scenarioSyncMinio)) {
            scenarioSyncMinio = new ScenarioSyncMinio();
            scenarioSyncMinio.setScenarioId(scenarioId);
            scenarioSyncMinio.setIsSync(CommConstants.NO_SYNC);
        } else {
            scenarioSyncMinio.setIsSync(isSync);
        }
        saveOrUpdate(scenarioSyncMinio);
    }

    private ScenarioSyncMinio getByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioSyncMinio> queryWrapper = Wrappers.lambdaQuery(ScenarioSyncMinio.class)
                .eq(ScenarioSyncMinio::getScenarioId, scenarioId);
        return getOne(queryWrapper);
    }
}
