package com.vire.code.scenario.common.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.common.entity.model.FileTracker;
import com.vire.code.scenario.common.service.IFileTrackerService;
import com.vire.code.scenario.common.mapper.FileTrackerMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class FileTrackerServiceImpl extends ServiceImpl<FileTrackerMapper, FileTracker>
        implements IFileTrackerService {

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addAll(List<String> paths, int type, Long businessId) {
        if (CollectionUtils.isEmpty(paths)) {
            return;
        }

        List<FileTracker> trackers = new ArrayList<>();
        for (String p : paths) {
            FileTracker fileTracker = new FileTracker();
            fileTracker.setPath(p);
            fileTracker.setType(type);
            fileTracker.setBusinessId(businessId);
            fileTracker.setDeleted(false);
            trackers.add(fileTracker);
        }

        saveBatch(trackers);
    }

    @Override
    public List<String> getAll(int type, Long businessId) {
        List<FileTracker> trackers = baseMapper.selectList(Wrappers.<FileTracker>lambdaQuery()
                .eq(FileTracker::getType, type)
                .eq(FileTracker::getBusinessId, businessId)
                .eq(FileTracker::isDeleted, false)
        );

        List<String> paths = new ArrayList<>();
        for (FileTracker tracker : trackers) {
            paths.add(tracker.getPath());
        }

        return paths;
    }

    @Override
    public void setFileDeleted(int type, Long businessId, List<String> paths) {
        if (CollectionUtils.isEmpty(paths)) {
            return;
        }

        FileTracker tracker = new FileTracker();
        tracker.setDeleted(true);
        baseMapper.update(
                tracker,
                Wrappers.<FileTracker>lambdaUpdate()
                        .eq(FileTracker::getType, type)
                        .eq(FileTracker::getBusinessId, businessId)
                        .in(FileTracker::getPath, paths)
        );
    }

}




