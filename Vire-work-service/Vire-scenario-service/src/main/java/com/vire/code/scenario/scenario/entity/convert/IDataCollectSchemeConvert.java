package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.form.DataCollectSchemeCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DataCollectSchemeModifyRequest;
import com.vire.code.scenario.scenario.entity.model.DataCollectScheme;
import com.vire.code.scenario.scenario.entity.vo.DataCollectSchemeVo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IDataCollectSchemeConvert {

    DataCollectSchemeVo toVo(DataCollectScheme entity);

    DataCollectScheme toEntity(DataCollectSchemeCreateRequest request);

    DataCollectScheme toEntity(DataCollectSchemeModifyRequest request);

}
