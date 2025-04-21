package com.vire.code.scenario.module.entity.convert;

import com.vire.code.scenario.module.entity.model.StateDict;
import com.vire.code.scenario.module.entity.vo.StateDictVo;
import com.vire.code.mapstruct.ConvertMapper;
import org.mapstruct.Mapper;

/**
 * <p>
 * Convert 转换器
 * </p>
 *
 * @author vire
 * @date 2024-03-28 16:31:37
 */
@Mapper(componentModel = "spring")
public interface IStateDictConvert extends ConvertMapper<StateDict, StateDictVo> {

}