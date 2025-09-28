package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.model.ExperimentSimpleSet;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 17:52
 */
public interface ExperimentSimpleSetMapper extends BaseMapper<ExperimentSimpleSet> {
    @Select("select data.* from SXD_EXPERIMENT_SIMPLE_SET, jsonb_array_elements_text(DATA) as data where ID = #{id} limit #{limit} offset #{offset}")
    List<String> getExperimentSimpleSetDataList(@Param("id") Long simpleSetId, @Param("limit") Long limit, @Param("offset") long offset);

    @Select("select data.* from SXD_EXPERIMENT_SIMPLE_SET, jsonb_array_elements_text(DATA) as data where ID = #{id}")
    List<String> getExperimentSimpleSetDataListNew(@Param("id") Long simpleSetId);
}
