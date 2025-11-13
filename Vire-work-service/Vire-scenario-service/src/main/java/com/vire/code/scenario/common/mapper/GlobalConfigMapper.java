package com.vire.code.scenario.common.mapper;

import com.vire.code.scenario.common.entity.model.GlobalConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface GlobalConfigMapper extends BaseMapper<GlobalConfig> {

    void delGlobalConfigByGrid(@Param("keys") List<Long> keys, @Param("type") String type);

}




