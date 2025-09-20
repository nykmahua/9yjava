package com.vire.code.scenario.common.service;

import com.vire.code.scenario.common.entity.model.GlobalConfig;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IGlobalConfigService extends IService<GlobalConfig> {

    void setConfig(String key, String type, String config);

    String getConfig(String key, String type);

}
