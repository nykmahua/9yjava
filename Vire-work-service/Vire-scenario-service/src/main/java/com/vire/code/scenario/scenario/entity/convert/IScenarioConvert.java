package com.vire.code.scenario.scenario.entity.convert;

import com.vire.code.mapstruct.ConvertMapper;
import com.vire.code.scenario.scenario.entity.form.ScenarioAddForm;
import com.vire.code.scenario.scenario.entity.form.ScenarioEditForm;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.vo.ScenarioVo;
import org.mapstruct.Mapper;

/**
 * <p>
 * 仿真想定表 Convert 转换器
 * </p>
 *
 * @author vire
 * @date 2024-05-13 08:55:09
 */
@Mapper(componentModel = "spring")
public interface IScenarioConvert extends ConvertMapper<Scenario, ScenarioVo> {

	Scenario addFormToEntity(ScenarioAddForm scenarioAddForm);

	Scenario editFormToEntity(ScenarioEditForm scenarioEditForm);

}