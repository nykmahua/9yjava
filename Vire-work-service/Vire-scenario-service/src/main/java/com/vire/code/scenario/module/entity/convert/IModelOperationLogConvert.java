package com.vire.code.scenario.module.entity.convert;

import com.vire.code.scenario.module.entity.model.ModelOperationLog;
import com.vire.code.scenario.module.entity.vo.ModelOperationLogVo;
import com.vire.code.mapstruct.ConvertMapper;
import org.mapstruct.Mapper;


/**
 * <p>
 * Convert 转换器
 * </p>
 *
 * @author vire
 * @date 2024-03-28 10:47:18
 */
@Mapper(componentModel = "spring")
public interface IModelOperationLogConvert extends ConvertMapper<ModelOperationLog, ModelOperationLogVo> {
}