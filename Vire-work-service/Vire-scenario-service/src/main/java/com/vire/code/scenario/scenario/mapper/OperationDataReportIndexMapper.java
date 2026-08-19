package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.model.OperationDataReportIndex;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.Date;

public interface OperationDataReportIndexMapper extends BaseMapper<OperationDataReportIndex> {

    @Update("UPDATE \"SXD_OPERATION_DATA_REPORT_INDEX\" " +
            "SET \"BUILD_TOKEN\" = #{buildToken}, \"STATUS\" = 'BUILDING', " +
            "\"UPDATED_TIME\" = #{updatedTime} " +
            "WHERE \"ID\" = #{indexId} AND \"SOURCE_FINGERPRINT\" = #{sourceFingerprint} " +
            "AND (\"BUILD_TOKEN\" IS NULL OR \"UPDATED_TIME\" < #{staleBefore})")
    int claimBuild(@Param("indexId") long indexId,
                   @Param("sourceFingerprint") String sourceFingerprint,
                   @Param("buildToken") String buildToken,
                   @Param("updatedTime") Date updatedTime,
                   @Param("staleBefore") Date staleBefore);
}
