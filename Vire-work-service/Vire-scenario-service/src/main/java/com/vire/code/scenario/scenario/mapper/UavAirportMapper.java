package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.model.UavAirport;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UavAirportMapper extends BaseMapper<UavAirport> {
    // 同一机场的整组保存串行执行，防止并发请求相互插入点位。
    @Select("SELECT * FROM SXD_UAV_AIRPORT WHERE ID = #{id} FOR UPDATE")
    UavAirport selectForUpdate(@Param("id") String id);
}
