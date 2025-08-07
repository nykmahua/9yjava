package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.dto.LcForceLocationDTO;
import com.vire.code.scenario.scenario.entity.model.LcForceLocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LcForceLocationMapper extends BaseMapper<LcForceLocation> {

    /**
     * 驻地信息新增
     *
     * @param forceLocationDTO
     */
    void insertLocation(@Param("dto") LcForceLocationDTO forceLocationDTO);

    /**
     * 根据驻地Id查询驻地信息
     *
     * @param locationId
     */
    LcForceLocationDTO getLocationByLocationId(@Param("locationId") Long locationId);

    /**
     * 驻地信息修改
     *
     * @param forceLocationDTO
     */
    void updateLocation(@Param("dto") LcForceLocationDTO forceLocationDTO);

    /**
     * 查询驻地信息
     *
     * @param
     */
    List<LcForceLocationDTO> getLocationList();
}
