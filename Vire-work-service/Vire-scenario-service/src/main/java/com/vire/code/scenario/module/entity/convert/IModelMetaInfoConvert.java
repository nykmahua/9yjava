package com.vire.code.scenario.module.entity.convert;

import com.vire.code.scenario.module.entity.form.ModelMetaInfoAddForm;
import com.vire.code.scenario.module.entity.model.ModelMetaInfo;
import com.vire.code.scenario.module.entity.vo.ModelMetaInfoVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/10 11:08
 */
@Mapper(componentModel = "spring")
public interface IModelMetaInfoConvert {

    ModelMetaInfo toEntity(ModelMetaInfoAddForm modelMetaInfoAddForm);

    ModelMetaInfoVo toVo(ModelMetaInfo modelMetaInfo);

    List<ModelMetaInfoVo> toVoList(List<ModelMetaInfo> infos);

}
