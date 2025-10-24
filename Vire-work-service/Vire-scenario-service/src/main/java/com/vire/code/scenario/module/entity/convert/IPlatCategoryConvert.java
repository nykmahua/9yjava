package com.vire.code.scenario.module.entity.convert;

import com.vire.code.scenario.module.entity.form.PlatCategoryCreateRequest;
import com.vire.code.scenario.module.entity.form.PlatCategoryModifyRequest;
import com.vire.code.scenario.module.entity.model.PlatCategory;
import com.vire.code.scenario.module.entity.vo.PlatCategoryTreeVo;
import org.mapstruct.Mapper;

import java.util.List;


@Mapper(componentModel = "spring")
public interface IPlatCategoryConvert {

    PlatCategoryTreeVo toVo(PlatCategory entity);

    List<PlatCategoryTreeVo> toVo(List<PlatCategory> entities);

    PlatCategory toEntity(PlatCategoryCreateRequest request);

    PlatCategory toEntity(PlatCategoryModifyRequest entity);

}