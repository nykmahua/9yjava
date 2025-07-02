package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.form.AddGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.form.EditGlobalLayerConfigPara;
import com.vire.code.scenario.scenario.entity.model.GlobalLayerConfig;
import com.vire.code.scenario.scenario.entity.vo.GlobalLayerConfigVo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IGlobalLayerConfigConvert {

    GlobalLayerConfigVo toVo(GlobalLayerConfig entity);

    GlobalLayerConfig toEntity(AddGlobalLayerConfigPara para);

    GlobalLayerConfig toEntity(EditGlobalLayerConfigPara para);

}
