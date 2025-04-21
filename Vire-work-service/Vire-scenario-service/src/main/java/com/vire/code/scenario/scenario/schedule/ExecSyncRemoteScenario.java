package com.vire.code.scenario.scenario.schedule;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryManager;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryStatusEnum;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryTaskInfo;
import com.vire.code.scenario.common.core.sync.SyncRemoteRepositoryTypeEnum;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.service.IScenarioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/12 11:18
 */
@Slf4j
@Component
public class ExecSyncRemoteScenario {

    @Autowired
    private IScenarioService scenarioService;

    /**
     * 每小时执行一次模型库的同步
     */
    @Scheduled(cron = "0 30 * * * ?")
    public void syncRemoteModelLibrary() {
        log.info("执行远程想定同步, 当前时间:{}", DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        Long latestSourceId = SyncRemoteRepositoryManager.getLatestSourceId(SyncRemoteRepositoryTypeEnum.SCENARIO.name());
        Integer remainCount = SyncRemoteRepositoryManager.getCanAddTaskNum(SyncRemoteRepositoryTypeEnum.SCENARIO.name());
        // 获取大于latestSourceId并且最大数量的maxCount的任务
        List<SyncRemoteRepositoryTaskInfo> data = getData(latestSourceId, remainCount);
        SyncRemoteRepositoryManager.addTask(data);
    }

    private List<SyncRemoteRepositoryTaskInfo> getData(Long latestSourceId, Integer remainCount) {
        Long tmpSourceId = latestSourceId;
        Page<Scenario> page = scenarioService.page(new Page<Scenario>(0, remainCount), new LambdaQueryWrapper<Scenario>()
                .select(Scenario::getId)
                .eq(Scenario::getIsDelete, CommonConstants.FALSE)
                .eq(Scenario::getIsRemote, CommonConstants.TRUE)
                .eq(Scenario::getStatus, SyncRemoteRepositoryStatusEnum.INIT.name())
                .gt(Scenario::getId, tmpSourceId));
        List<Scenario> records = new ArrayList<>(page.getRecords());
        // 如果records的数量 < maxCount，则重置tmpSourceId再次查询, 以此来正确处理循环查询
        if (records.size() < remainCount && latestSourceId != 0) {
            tmpSourceId = 0L;
            List<Scenario> records1 = scenarioService.page(new Page<>(0, remainCount), new LambdaQueryWrapper<Scenario>()
                    .select(Scenario::getId)
                    .eq(Scenario::getIsDelete, CommonConstants.FALSE)
                    .eq(Scenario::getIsRemote, CommonConstants.TRUE)
                    .eq(Scenario::getStatus, SyncRemoteRepositoryStatusEnum.INIT.name())
                    .gt(Scenario::getId, tmpSourceId).le(Scenario::getId, latestSourceId)).getRecords();
            records.addAll(records1);
        }
        return records.stream().map(a -> {
            SyncRemoteRepositoryTaskInfo syncRemoteRepositoryTaskInfo = new SyncRemoteRepositoryTaskInfo();
            syncRemoteRepositoryTaskInfo.setType(SyncRemoteRepositoryTypeEnum.MODEL_LIBRARY.name());
            syncRemoteRepositoryTaskInfo.setSourceId(a.getId());
            return syncRemoteRepositoryTaskInfo;
        }).collect(Collectors.toList());
    }
}
