package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 模型实列化基本信息
 *
 * @author vire
 * @date 2021/10/8 15:34
 */
@ApiModel(value = "平台组件和参数", description = "平台组件和参数")
public class ModuleInfoAggregationVo {
    @ApiModelProperty("组件信息")
    private ModuleVo moduleVo;
    /**
     * 模型基本信息
     */
    @ApiModelProperty("参数信息")
    private List<ModuleParametersVo> moduleParametersVo;

    @ApiModelProperty("平台组件关系")
    private ModuleSubmoduleVo moduleSubmoduleVo;

    public ModuleVo getModuleVo() {
        return moduleVo;
    }

    public void setModuleVo(ModuleVo moduleVo) {
        this.moduleVo = moduleVo;
    }

    public List<ModuleParametersVo> getModuleParametersVo() {
        return moduleParametersVo;
    }

    public void setModuleParametersVo(List<ModuleParametersVo> moduleParametersVo) {
        this.moduleParametersVo = moduleParametersVo;
    }

    public ModuleSubmoduleVo getModuleSubmoduleVo() {
        return moduleSubmoduleVo;
    }

    public void setModuleSubmoduleVo(ModuleSubmoduleVo moduleSubmoduleVo) {
        this.moduleSubmoduleVo = moduleSubmoduleVo;
    }
}

