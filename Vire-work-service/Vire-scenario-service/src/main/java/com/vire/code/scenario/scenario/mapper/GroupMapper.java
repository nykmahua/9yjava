package com.vire.code.scenario.scenario.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vire.code.scenario.scenario.entity.dto.GroupScenarioCountDto;
import com.vire.code.scenario.scenario.entity.model.Group;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 17:52
 */
public interface GroupMapper extends BaseMapper<Group> {

    List<GroupScenarioCountDto> countScenarioByGroup(@Param("groupIds") List<Long> groupIds);
}
