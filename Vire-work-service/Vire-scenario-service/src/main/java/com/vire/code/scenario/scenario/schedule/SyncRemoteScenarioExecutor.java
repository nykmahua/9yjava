package com.vire.code.scenario.scenario.schedule;

import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryExecutor;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryTypeEnum;
import com.vire.code.scenario.scenario.service.IScenarioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/17 11:29
 */
@Slf4j
@Component
public class SyncRemoteScenarioExecutor implements SyncRemoteRepositoryExecutor {

    @Autowired
    private IScenarioService scenarioService;

    @Override
    public String getType() {
        return SyncRemoteRepositoryTypeEnum.SCENARIO.name();
    }

    @Override
    public boolean startSyncing(Long libraryId) {
        return scenarioService.startSyncing(libraryId);
    }

    @Override
    public boolean endSyncing(Long libraryId) {
        return scenarioService.endSyncing(libraryId);
    }

    @Override
    public void execute(Long sourceId) {
        log.info("执行远程同步想定:{}", sourceId);
        scenarioService.syncRemoteScenario(sourceId);
    }
}
