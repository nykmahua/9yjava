package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.model.Platform;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.entity.form.PlatformCreateRequest;
import com.vire.code.scenario.scenario.entity.form.PlatformModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 想定平台表数据转换
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:55:54
 */
@Mapper(componentModel = "spring")
public interface IPlatformConvert {

    Platform toEntity(PlatformCreateRequest request);

    Platform toEntity(PlatformModifyRequest request);

    PlatformVo toVo(Platform entity);

    List<PlatformVo> toVo(List<Platform> entities);

}