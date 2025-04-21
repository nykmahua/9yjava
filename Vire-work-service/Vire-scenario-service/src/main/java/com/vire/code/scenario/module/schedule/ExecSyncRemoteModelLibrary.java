package com.vire.code.scenario.module.schedule;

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
public class ExecSyncRemoteModelLibrary {

    @Autowired
    private IModelLibraryService modelLibraryService;

    /**
     * 每小时执行一次模型库的同步
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void syncRemoteModelLibrary() {
        log.info("执行远程模型库同步, 当前时间:{}", DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        Long latestSourceId = SyncRemoteRepositoryManager.getLatestSourceId(SyncRemoteRepositoryTypeEnum.MODEL_LIBRARY.name());
        Integer remainCount = SyncRemoteRepositoryManager.getCanAddTaskNum(SyncRemoteRepositoryTypeEnum.MODEL_LIBRARY.name());
        // 获取大于latestSourceId并且最大数量的maxCount的任务
        List<SyncRemoteRepositoryTaskInfo> data = getData(latestSourceId, remainCount);
        SyncRemoteRepositoryManager.addTask(data);
    }

    private List<SyncRemoteRepositoryTaskInfo> getData(Long latestSourceId, Integer remainCount) {
        Long tmpSourceId = latestSourceId;
        Page<ModelLibrary> page = modelLibraryService.page(new Page<ModelLibrary>(0, remainCount), new LambdaQueryWrapper<ModelLibrary>()
                .select(ModelLibrary::getId)
                .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                .eq(ModelLibrary::getIsRemote, CommonConstants.TRUE)
                .eq(ModelLibrary::getStatus, SyncRemoteRepositoryStatusEnum.INIT.name())
                .gt(ModelLibrary::getId, tmpSourceId));
        List<ModelLibrary> records = new ArrayList<>(page.getRecords());
        // 如果records的数量 < maxCount，则重置tmpSourceId再次查询, 以此来正确处理循环查询
        if (records.size() < remainCount && latestSourceId != 0) {
            tmpSourceId = 0L;
            List<ModelLibrary> records1 = modelLibraryService.page(new Page<ModelLibrary>(0, remainCount), new LambdaQueryWrapper<ModelLibrary>()
                    .select(ModelLibrary::getId)
                    .eq(ModelLibrary::getIsDelete, CommonConstants.FALSE)
                    .eq(ModelLibrary::getIsRemote, CommonConstants.TRUE)
                    .eq(ModelLibrary::getStatus, SyncRemoteRepositoryStatusEnum.INIT.name())
                    .gt(ModelLibrary::getId, tmpSourceId).le(ModelLibrary::getId, latestSourceId)).getRecords();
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
