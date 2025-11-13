package com.vire.code.evaluate.entity.convert;

import com.vire.code.evaluate.entity.model.OriginDataSet;
import com.vire.code.evaluate.entity.vo.OriginDataSetVo;
import com.vire.code.evaluate.entity.form.OriginDataSetCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataSetModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 原始数据集数据转换
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@Mapper(componentModel = "spring")
public interface IOriginDataSetConvert {

    OriginDataSet toEntity(OriginDataSetCreateRequest request);

    OriginDataSet toEntity(OriginDataSetModifyRequest request);

    OriginDataSetVo toVo(OriginDataSet entity);

    List<OriginDataSetVo> toVo(List<OriginDataSet> entities);

}