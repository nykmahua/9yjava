package com.vire.code.scenario.module.entity.dto;

import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.ParaModuleParameters;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2024/6/3 10:22
 */
public class ParamModuleDTO implements Serializable {
	private ParaModule paraModule;
	private List<ParaModuleParameters> parametersList;

	public ParaModule getParaModule() {
		return paraModule;
	}

	public void setParaModule(ParaModule paraModule) {
		this.paraModule = paraModule;
	}

	public List<ParaModuleParameters> getParametersList() {
		return parametersList;
	}

	public void setParametersList(List<ParaModuleParameters> parametersList) {
		this.parametersList = parametersList;
	}
}
