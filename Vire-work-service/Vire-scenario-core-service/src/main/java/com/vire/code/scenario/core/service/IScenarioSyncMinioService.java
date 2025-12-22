package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioSyncMinio;

/**
 * <p>
 * 想定同步minio表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-20 14:59:28
 */
public interface IScenarioSyncMinioService extends IService<ScenarioSyncMinio> {


    /**
     * 同步至新打开想定本地文件
     * @param scenarioId 想定 ID
     * @param localPath 本地路径
     * @param startUpFile 想定启动文件
     */
    void sync(Long scenarioId,String localPath,String startUpFile);


    /**
     * 编辑是否同步状态
     * @param scenarioId 想定 ID
     * @param isSync 是否同步
     */
    void editSync(Long scenarioId,Integer isSync);

}