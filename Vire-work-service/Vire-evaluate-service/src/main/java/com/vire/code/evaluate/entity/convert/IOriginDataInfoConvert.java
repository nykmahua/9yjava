package com.vire.code.evaluate.entity.convert;

import com.vire.code.evaluate.entity.model.OriginDataInfo;
import com.vire.code.evaluate.entity.vo.OriginDataInfoVo;
import com.vire.code.evaluate.entity.form.OriginDataInfoCreateRequest;
import com.vire.code.evaluate.entity.form.OriginDataInfoModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 原始数据项信息数据转换
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-11-11 19:26:47
 */
@Mapper(componentModel = "spring")
public interface IOriginDataInfoConvert {

    OriginDataInfo toEntity(OriginDataInfoCreateRequest request);

    OriginDataInfo toEntity(OriginDataInfoModifyRequest request);

    OriginDataInfoVo toVo(OriginDataInfo entity);

    List<OriginDataInfoVo> toVo(List<OriginDataInfo> entities);

}