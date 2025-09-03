package com.vire.code.scenario.common.service;

import com.vire.code.scenario.common.entity.model.FileTracker;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IFileTrackerService extends IService<FileTracker> {

    void addAll(List<String> paths, int type, Long businessId);

    List<String> getAll(int type, Long businessId);

    void setFileDeleted(int type, Long businessId, List<String> paths);

}
