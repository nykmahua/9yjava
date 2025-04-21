package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.model.RecentAccessScenario;
import com.vire.code.scenario.scenario.entity.vo.RecentAccessScenarioListInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 18:26
 */
public interface RecentAccessScenarioMapper extends BaseMapper<RecentAccessScenario> {

    void deleteExtraAccess(@Param("userId") Long userId, @Param("limit") Integer limit);

    List<RecentAccessScenarioListInfo> selectRecentList(@Param("userId") Long userId, @Param("limit") Integer limit);
}
