package com.vire.code.scenario.module.entity.convert;

import com.vire.code.scenario.module.entity.form.RecentAccessAddReq;
import com.vire.code.scenario.module.entity.model.RecentAccessParaModule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * @author liaojc
 * @date 2024/8/29 9:02
 */
@Mapper(componentModel = "spring")
public interface IRecentAccessModuleConvert {

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "accessTime", ignore = true),
            @Mapping(target = "accessBy", source = "userId")
    })
    RecentAccessParaModule toEntity(RecentAccessAddReq req);
}
