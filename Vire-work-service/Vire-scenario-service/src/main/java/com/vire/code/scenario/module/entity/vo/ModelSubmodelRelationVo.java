package com.vire.code.scenario.module.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;

/**
 * <p>
 * VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-03-20 11:08:26
 */
@ApiModel(value = "ModelSubmodelRelationVo", description = "")
public class ModelSubmodelRelationVo extends BaseQueryVo {

    private Long id;

    private Long modelId;

    private Long submodelId;

    private Long theSameModelingModelId;

    private String submodelType;

    public Long getId() {
        return id;
    }

    public ModelSubmodelRelationVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getModelId() {
        return modelId;
    }

    public ModelSubmodelRelationVo setModelId(Long modelId) {
        this.modelId = modelId;
        return this;
    }

    public Long getSubmodelId() {
        return submodelId;
    }

    public ModelSubmodelRelationVo setSubmodelId(Long submodelId) {
        this.submodelId = submodelId;
        return this;
    }

    public Long getTheSameModelingModelId() {
        return theSameModelingModelId;
    }

    public ModelSubmodelRelationVo setTheSameModelingModelId(Long theSameModelingModelId) {
        this.theSameModelingModelId = theSameModelingModelId;
        return this;
    }

    public String getSubmodelType() {
        return submodelType;
    }

    public ModelSubmodelRelationVo setSubmodelType(String submodelType) {
        this.submodelType = submodelType;
        return this;
    }

    @Override
    public String toString() {
        return "ModelSubmodelRelation{" +
                "id = " + id +
                ", modelId = " + modelId +
                ", submodelId = " + submodelId +
                ", theSameModelingModelId = " + theSameModelingModelId +
                ", submodelType = " + submodelType +
                "}";
    }
}
