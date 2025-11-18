package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.model.LcForceProgramming;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LcForceProgrammingMapper extends BaseMapper<LcForceProgramming> {

    void deleteBatchForceIds(@Param("forceIds") List<Long> forceIds);
}
