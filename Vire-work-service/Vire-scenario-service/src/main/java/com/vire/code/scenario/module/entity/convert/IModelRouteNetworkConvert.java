package com.vire.code.scenario.module.entity.convert;

import com.vire.code.mapstruct.ConvertMapper;
import com.vire.code.scenario.module.entity.form.ModelRouteNetworkCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelRouteNetworkModifyRequest;
import com.vire.code.scenario.module.entity.model.ModelRouteNetwork;
import com.vire.code.scenario.module.entity.vo.ModelRouteNetworkVo;
import org.mapstruct.Mapper;

/**
 * <p>
 * 路网数据 Convert 转换器
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-07-22 09:43:41
 */
@Mapper(componentModel = "spring")
public interface IModelRouteNetworkConvert extends ConvertMapper<ModelRouteNetwork, ModelRouteNetworkVo> {

    ModelRouteNetwork toEntity(ModelRouteNetworkCreateRequest request);

    ModelRouteNetwork toEntity(ModelRouteNetworkModifyRequest request);


}