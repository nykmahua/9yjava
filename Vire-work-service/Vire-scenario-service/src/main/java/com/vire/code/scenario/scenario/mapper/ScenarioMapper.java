package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 仿真想定表 Mapper 接口
 * </p>
 *
 * @author vire
 * @date 2024-05-13 08:55:09
 */
public interface ScenarioMapper extends BaseMapper<Scenario> {

    List<Scenario> listInGroup(@Param("groupId") Long groupId,
                               @Param("searchKey") String searchKey,
                               @Param("tagName") String tagName,
                               @Param("startTime") String startTime,
                               @Param("endTime") String endTime,
                               @Param("isCase") boolean isCase,
                               @Param("userId") Long userId,
                               @Param("orderBy") String orderBy,
                               @Param("asc") boolean asc);


    List<Long> canViewScenarioIdCollection(@Param("userId") Long userId);

    void increaseViewCount(@Param("scenarioId") Long scenarioId);

}
