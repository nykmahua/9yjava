package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.form.RoutePlanCreateRequest;
import com.vire.code.scenario.scenario.entity.form.RoutePlanModifyRequest;
import com.vire.code.scenario.scenario.entity.model.RoutePlan;
import com.vire.code.scenario.scenario.entity.vo.RoutePlanVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 路径规划表数据转换
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 14:18:49
 */
@Mapper(componentModel = "spring")
public interface IRoutePlanConvert {

    RoutePlan toEntity(RoutePlanCreateRequest request);

    RoutePlan toEntity(RoutePlanModifyRequest request);

    RoutePlanVo toVo(RoutePlan entity);

    List<RoutePlanVo> toVo(List<RoutePlan> entities);

}