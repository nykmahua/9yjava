package com.vire.code.scenario.module.entity.convert;


import com.vire.code.scenario.module.entity.model.ModelAttr;
import com.vire.code.scenario.module.entity.vo.ModelAttrVo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IModelAttrConvert {

    ModelAttrVo toVo(ModelAttr entity);

}
