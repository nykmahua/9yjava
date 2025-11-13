package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.model.LcForceAttribute;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LcForceAttributeMapper extends BaseMapper<LcForceAttribute> {

    void deleteBatchAttributeIds(@Param("forceIds") List<Long> forceIds);

}
