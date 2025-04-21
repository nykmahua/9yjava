package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.form.RecentAccessAddReq;
import com.vire.code.scenario.scenario.entity.model.RecentAccessScenario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * @author liaojc
 * @date 2024/8/29 9:02
 */
@Mapper(componentModel = "spring")
public interface IRecentAccessScenarioConvert {

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "accessTime", ignore = true),
            @Mapping(target = "accessBy", source = "userId")
    })
    RecentAccessScenario toEntity(RecentAccessAddReq req);
}
