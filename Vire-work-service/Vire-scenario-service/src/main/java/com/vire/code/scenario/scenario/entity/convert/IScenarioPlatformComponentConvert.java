package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.scenario.scenario.entity.model.ScenarioPlatformComponent;
import com.vire.code.scenario.scenario.entity.vo.ScenarioPlatformComponentVo;
import com.vire.code.scenario.scenario.entity.form.ScenarioPlatformComponentCreateRequest;
import com.vire.code.scenario.scenario.entity.form.ScenarioPlatformComponentModifyRequest;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * <p>
 * 想定平台组件数据转换
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-18 10:37:25
 */
@Mapper(componentModel = "spring")
public interface IScenarioPlatformComponentConvert {

    ScenarioPlatformComponent toEntity(ScenarioPlatformComponentCreateRequest request);

    ScenarioPlatformComponent toEntity(ScenarioPlatformComponentModifyRequest request);

    ScenarioPlatformComponentVo toVo(ScenarioPlatformComponent entity);

    List<ScenarioPlatformComponentVo> toVo(List<ScenarioPlatformComponent> entities);

}