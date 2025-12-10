package com.vire.code.scenario.module.entity.convert;

import com.vire.code.scenario.module.entity.model.LoadoutScheme;
import com.vire.code.scenario.module.entity.vo.LoadoutSchemeVo;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeCreateRequest;
import com.vire.code.scenario.module.entity.form.LoadoutSchemeModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 挂载方案数据转换
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-12-10 14:18:37
 */
@Mapper(componentModel = "spring")
public interface ILoadoutSchemeConvert {

    LoadoutScheme toEntity(LoadoutSchemeCreateRequest request);

    LoadoutScheme toEntity(LoadoutSchemeModifyRequest request);

    LoadoutSchemeVo toVo(LoadoutScheme entity);

    List<LoadoutSchemeVo> toVo(List<LoadoutScheme> entities);

}