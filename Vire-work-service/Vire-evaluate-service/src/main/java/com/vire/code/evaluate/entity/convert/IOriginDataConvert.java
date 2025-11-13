package com.vire.code.evaluate.entity.convert;

import com.vire.code.evaluate.entity.model.OriginData;
import com.vire.code.evaluate.entity.vo.OriginDataVo;
import com.vire.code.evaluate.entity.form.OriginDataCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 原始数据数据转换
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@Mapper(componentModel = "spring")
public interface IOriginDataConvert {

    OriginData toEntity(OriginDataCreateRequest request);

    OriginData toEntity(OriginDataModifyRequest request);

    OriginDataVo toVo(OriginData entity);

    List<OriginDataVo> toVo(List<OriginData> entities);

}