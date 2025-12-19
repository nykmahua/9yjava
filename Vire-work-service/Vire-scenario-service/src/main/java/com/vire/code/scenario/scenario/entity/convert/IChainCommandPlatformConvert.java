package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.model.ChainCommandPlatform;
import com.vire.code.scenario.scenario.entity.vo.ChainCommandPlatformVo;
import com.vire.code.scenario.scenario.entity.form.ChainCommandPlatformCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ChainCommandPlatformModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 指挥链平台表数据转换
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 16:04:49
 */
@Mapper(componentModel = "spring")
public interface IChainCommandPlatformConvert {

    ChainCommandPlatform toEntity(ChainCommandPlatformCreateRequest request);

    ChainCommandPlatform toEntity(ChainCommandPlatformModifyRequest request);

    ChainCommandPlatformVo toVo(ChainCommandPlatform entity);

    List<ChainCommandPlatformVo> toVo(List<ChainCommandPlatform> entities);

}