package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

;

/**
 * 添加新的组件模型
 *
 * @author vire
 * @date 2021/10/9 10:39
 */
@ApiModel("模内部链接表单")
public class ParaModuleLinkForm implements Serializable {

    @ApiModelProperty(value = "id")
    @NotNull(message = "id不能为空")
    private Long id;

    @ApiModelProperty(value = "内部链接")
    private String modelInternalLinkBlob;


    public Long getId() {
        return id;
    }

    public ParaModuleLinkForm setId(Long id) {
        this.id = id;
        return this;
    }

    public String getModelInternalLinkBlob() {
        return modelInternalLinkBlob;
    }

    public ParaModuleLinkForm setModelInternalLinkBlob(String modelInternalLinkBlob) {
        this.modelInternalLinkBlob = modelInternalLinkBlob;
        return this;
    }
}
