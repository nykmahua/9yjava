package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.vo.ScenarioListInfoVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/29 18:00
 */
@Mapper(componentModel = "spring")
public interface IScenarioCustomConvert {

    @Mappings(value = {
            @Mapping(target = "remark", source = "described"),
            @Mapping(target = "authorId", source = "userId"),
            @Mapping(target = "authorName", source = "author")
    })
    ScenarioListInfoVo toEntity(Scenario scenario);

    List<ScenarioListInfoVo> toList(List<Scenario> scenarios);
}
