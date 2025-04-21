package com.vire.code.scenario.module.entity.convert;

import com.vire.code.scenario.module.entity.form.ModelSubmodelRelationAddForm;
import com.vire.code.scenario.module.entity.model.ModelSubmodelRelation;
import com.vire.code.scenario.module.entity.vo.ModelSubmodelRelationVo;
import com.vire.code.mapstruct.ConvertMapper;
import org.mapstruct.Mapper;

/**
 * <p>
 * Convert 转换器
 * </p>
 *
 * @author vire
 * @date 2024-03-20 11:08:26
 */
@Mapper(componentModel = "spring")
public interface IModelSubmodelRelationConvert extends ConvertMapper<ModelSubmodelRelation, ModelSubmodelRelationVo> {

    ModelSubmodelRelation toModelSubmodelRelation(ModelSubmodelRelationAddForm submodelRelationAddForm);
}