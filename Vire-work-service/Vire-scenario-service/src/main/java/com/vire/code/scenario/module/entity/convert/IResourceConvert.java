package com.vire.code.scenario.module.entity.convert;

import com.vire.code.scenario.module.entity.form.ResourceAddForm;
import com.vire.code.scenario.module.entity.form.ResourceUpdateForm;
import com.vire.code.scenario.module.entity.model.Resource;
import com.vire.code.scenario.module.entity.vo.ResourceVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 19:13
 */
@Mapper(componentModel = "spring")
public interface IResourceConvert {

    Resource toEntity(ResourceAddForm form);
}
