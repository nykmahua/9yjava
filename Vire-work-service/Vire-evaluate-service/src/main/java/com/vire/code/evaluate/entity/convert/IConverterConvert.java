package com.vire.code.evaluate.entity.convert;

import com.vire.code.evaluate.entity.model.Converter;
import com.vire.code.evaluate.entity.vo.ConverterVo;
import com.vire.code.evaluate.entity.form.ConverterCreateRequest;
import com.vire.code.evaluate.entity.form.ConverterModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 数据转换器数据转换
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:21:06
 */
@Mapper(componentModel = "spring")
public interface IConverterConvert {

    Converter toEntity(ConverterCreateRequest request);

    Converter toEntity(ConverterModifyRequest request);

    ConverterVo toVo(Converter entity);

    List<ConverterVo> toVo(List<Converter> entities);

}