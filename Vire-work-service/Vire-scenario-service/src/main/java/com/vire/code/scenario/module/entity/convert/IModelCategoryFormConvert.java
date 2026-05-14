package com.vire.code.scenario.module.entity.convert;

import com.vire.code.mapstruct.ConvertMapper;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.vo.ModelCategoryFormTreeVo;
import com.vire.code.scenario.module.entity.vo.ModelCategoryFormVo;
import com.vire.code.scenario.module.entity.vo.ShortcutCategoryTreeVo;
import org.mapstruct.Mapper;


/**
 * <p>
 * Convert 转换器
 * </p>
 *
 * @author vire
 * @date 2024-03-21 16:07:07
 */
@Mapper(componentModel = "spring")
public interface IModelCategoryFormConvert extends ConvertMapper<ModelCategoryForm, ModelCategoryFormVo> {

    ShortcutCategoryTreeVo toShortcutCategoryTreeVo(ModelCategoryFormTreeVo modelCategoryFormTreeVo);

    ModelCategoryFormTreeVo copyFormTree(ModelCategoryFormTreeVo modelCategoryFormTreeVo);

}
