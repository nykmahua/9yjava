package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.form.DSConfigCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DSConfigModifyRequest;
import com.vire.code.scenario.scenario.entity.model.DistributedSimulationConfig;
import com.vire.code.scenario.scenario.entity.vo.DSConfigVo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IDSConfigConvert {

    DSConfigVo toVo(DistributedSimulationConfig entity);

    DistributedSimulationConfig toEntity(DSConfigCreateRequest request);

    DistributedSimulationConfig toEntity(DSConfigModifyRequest request);

}
