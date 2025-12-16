package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.model.Environmental;
import com.vire.code.scenario.scenario.entity.vo.EnvironmentalVo;
import com.vire.code.scenario.scenario.entity.form.EnvironmentalCreateRequest;
import com.vire.code.scenario.scenario.entity.form.EnvironmentalModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 想定环境模型表数据转换
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:55:54
 */
@Mapper(componentModel = "spring")
public interface IEnvironmentalConvert {

    Environmental toEntity(EnvironmentalCreateRequest request);

    Environmental toEntity(EnvironmentalModifyRequest request);

    EnvironmentalVo toVo(Environmental entity);

    List<EnvironmentalVo> toVo(List<Environmental> entities);

}