package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.form.DSNodeCreateRequest;
import com.vire.code.scenario.scenario.entity.form.DSNodeModifyRequest;
import com.vire.code.scenario.scenario.entity.model.DistributedSimulationNode;
import com.vire.code.scenario.scenario.entity.vo.DSNodeVo;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IDSNodeConvert {

    DSNodeVo toVo(DistributedSimulationNode entity);

    List<DSNodeVo> toVo(List<DistributedSimulationNode> entity);

    DistributedSimulationNode toEntity(DSNodeCreateRequest request);

    DistributedSimulationNode toEntity(DSNodeModifyRequest request);

}
