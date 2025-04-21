package com.vire.code.scenario.module.schedule;

import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryExecutor;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryTypeEnum;
import com.vire.code.scenario.module.service.IModelLibraryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/17 11:29
 */
@Slf4j
@Component
public class SyncRemoteModelLibraryExecutor implements SyncRemoteRepositoryExecutor {

    @Autowired
    private IModelLibraryService modelLibraryService;

    @Override
    public String getType() {
        return SyncRemoteRepositoryTypeEnum.MODEL_LIBRARY.name();
    }

    @Override
    public boolean startSyncing(Long libraryId) {
        return modelLibraryService.startSyncing(libraryId);
    }

    @Override
    public boolean endSyncing(Long libraryId) {
        return modelLibraryService.endSyncing(libraryId);
    }

    @Override
    public void execute(Long sourceId) throws Exception {
        log.info("执行远程同步模型库:{}", sourceId);
        modelLibraryService.syncRemoteLibrary(sourceId);
    }
}
