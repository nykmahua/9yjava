package com.vire.code.scenario.module.entity.dto;

import com.vire.code.scenario.module.entity.model.ModelSubmodelRelation;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.ParaModuleParameters;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuql
 * @description:
 * @date 2024/5/15 9:14
 */
public class PlatformDTO implements Serializable {

	/**
	 * 平台信息
	 */
	private ParaModule platform;
	/**
	 * 组件集合
	 */
	private List<ParaModule> submoduleList;
	/**
	 * 父子关系
	 */
	private List<ModelSubmodelRelation> relationList;
	/**
	 * 参数集合
	 */
	private List<ParaModuleParameters> parametersList;

	public ParaModule getPlatform() {
		return platform;
	}

	public void setPlatform(ParaModule platform) {
		this.platform = platform;
	}

	public List<ParaModule> getSubmoduleList() {
		return submoduleList;
	}

	public void setSubmoduleList(List<ParaModule> submoduleList) {
		this.submoduleList = submoduleList;
	}

	public List<ModelSubmodelRelation> getRelationList() {
		return relationList;
	}

	public void setRelationList(List<ModelSubmodelRelation> relationList) {
		this.relationList = relationList;
	}

	public List<ParaModuleParameters> getParametersList() {
		return parametersList;
	}

	public void setParametersList(List<ParaModuleParameters> parametersList) {
		this.parametersList = parametersList;
	}
}
