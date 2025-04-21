package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.vire.code.entity.vo.BaseQueryVo;

/**
 * <p>
 * 平台组件关系 VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-05-14 21:05:53
 */
@ApiModel(value = "平台组件关系Vo对象", description = "平台组件关系")
public class ModuleSubmoduleVo extends BaseQueryVo {

    private Long id;

    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    private Long modelId;

    /**
     * 组件ID
     */
    @ApiModelProperty("组件ID")
    private Long submodelId;

    /**
     * 组件模板ID
     */
    @ApiModelProperty("组件模板ID")
    private Long theSameModelingModelId;

    /**
     * 组件类型
     */
    @ApiModelProperty("组件类型")
    private String submodelType;

    public Long getId() {
        return id;
    }

    public ModuleSubmoduleVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getModelId() {
        return modelId;
    }

    public ModuleSubmoduleVo setModelId(Long modelId) {
        this.modelId = modelId;
        return this;
    }

    public Long getSubmodelId() {
        return submodelId;
    }

    public ModuleSubmoduleVo setSubmodelId(Long submodelId) {
        this.submodelId = submodelId;
        return this;
    }

    public Long getTheSameModelingModelId() {
        return theSameModelingModelId;
    }

    public ModuleSubmoduleVo setTheSameModelingModelId(Long theSameModelingModelId) {
        this.theSameModelingModelId = theSameModelingModelId;
        return this;
    }

    public String getSubmodelType() {
        return submodelType;
    }

    public ModuleSubmoduleVo setSubmodelType(String submodelType) {
        this.submodelType = submodelType;
        return this;
    }

    @Override
    public String toString() {
        return "ModuleSubmodule{" +
            "id = " + id +
            ", modelId = " + modelId +
            ", submodelId = " + submodelId +
            ", theSameModelingModelId = " + theSameModelingModelId +
            ", submodelType = " + submodelType +
        "}";
    }
}
