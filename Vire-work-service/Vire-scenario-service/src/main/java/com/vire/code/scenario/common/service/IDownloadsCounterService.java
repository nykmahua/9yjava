package com.vire.code.scenario.common.service;

import com.vire.code.scenario.common.entity.model.DownloadsCounter;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;


public interface IDownloadsCounterService extends IService<DownloadsCounter> {

    int getDownloads(int type, Long businessId);

    Map<Long, Integer> getDownloads(int type, List<Long> businessIds);

    void increase(int type, long businessId);

}
