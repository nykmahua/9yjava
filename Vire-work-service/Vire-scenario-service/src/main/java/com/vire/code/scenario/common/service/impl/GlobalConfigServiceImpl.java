package com.vire.code.scenario.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.common.entity.model.GlobalConfig;
import com.vire.code.scenario.common.service.IGlobalConfigService;
import com.vire.code.scenario.common.mapper.GlobalConfigMapper;
import org.springframework.stereotype.Service;

@Service
public class GlobalConfigServiceImpl extends ServiceImpl<GlobalConfigMapper, GlobalConfig>
        implements IGlobalConfigService {

    @Override
    public void setConfig(String key, String type, String config) {
        LambdaQueryWrapper<GlobalConfig> query = Wrappers.<GlobalConfig>lambdaQuery()
                .eq(GlobalConfig::getType, type)
                .eq(GlobalConfig::getKey, key);
        GlobalConfig globalConfig = baseMapper.selectOne(query);
        if (globalConfig == null) {
            globalConfig = new GlobalConfig();
            globalConfig.setKey(key);
            globalConfig.setType(type);
            globalConfig.setConfig(config);
            this.baseMapper.insert(globalConfig);
        } else {
            globalConfig.setConfig(config);
            this.baseMapper.updateById(globalConfig);
        }
    }

    @Override
    public String getConfig(String key, String type) {
        LambdaQueryWrapper<GlobalConfig> query = Wrappers.<GlobalConfig>lambdaQuery()
                .eq(GlobalConfig::getType, type)
                .eq(GlobalConfig::getKey, key);
        GlobalConfig globalConfig = baseMapper.selectOne(query);
        if (globalConfig == null) {
            return null;
        } else {
            return globalConfig.getConfig();
        }
    }

}




