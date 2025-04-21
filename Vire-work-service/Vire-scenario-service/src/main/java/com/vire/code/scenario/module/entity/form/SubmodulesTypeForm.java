package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * @author liaojc
 * @date 2024/4/22 10:40
 */
@ApiModel(value = "挂载组件查询表单", description = "挂载组件查询表单")
public class SubmodulesTypeForm {

    @NotNull(message = "id不能为空")
    @ApiModelProperty("id")
    private Long id;
    @NotNull(message = "类型不能为空")
    @ApiModelProperty("类型")
    private String type;

    public Long getId() {
        return id;
    }

    public SubmodulesTypeForm setId(Long id) {
        this.id = id;
        return this;
    }

    public String getType() {
        return type;
    }

    public SubmodulesTypeForm setType(String type) {
        this.type = type;
        return this;
    }
}
