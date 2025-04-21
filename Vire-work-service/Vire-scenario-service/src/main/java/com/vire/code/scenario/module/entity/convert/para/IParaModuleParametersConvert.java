package com.vire.code.scenario.module.entity.convert.para;


import com.vire.code.scenario.module.entity.form.para.ParaModuleParametersAddForm;
import com.vire.code.scenario.module.entity.form.para.ParaModuleParametersEditForm;
import com.vire.code.scenario.module.entity.form.para.ParaModuleParametersForm;
import com.vire.code.scenario.module.entity.model.ParaModuleParameters;
import com.vire.code.scenario.module.entity.vo.ModuleFieldVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleParametersVo;
import com.vire.code.mapstruct.ConvertMapper;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IParaModuleParametersConvert extends ConvertMapper<ParaModuleParameters, ParaModuleParametersVo> {

    List<ParaModuleParameters> toParaModuleParameters(List<ParaModuleParametersForm> forms);


    ParaModuleParameters formToParaModuleParameters(ParaModuleParametersEditForm moduleParametersEditForm);

    List<ParaModuleParameters> formToParaModuleParametersList(List<ParaModuleParametersEditForm> moduleParametersEditForms);

    ParaModuleParameters formToParaModuleParameters(ParaModuleParametersAddForm moduleParametersAddForm);

    List<ModuleFieldVo> toModuleFieldVo(List<ParaModuleParameters> parameters);
}
