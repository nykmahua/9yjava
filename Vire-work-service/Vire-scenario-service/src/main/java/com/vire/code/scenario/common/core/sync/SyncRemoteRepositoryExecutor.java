package com.vire.code.scenario.common.core.sync;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/17 9:46
 */
public interface SyncRemoteRepositoryExecutor {

    String getType();

    /**
     * @return 是否成功设置同步中状态
     */
    boolean startSyncing(Long sourceId);

    boolean endSyncing(Long sourceId);

    /**
     * 执行实际的同步远程仓库
     *
     * @param sourceId
     */
    void execute(Long sourceId) throws Exception;
}
