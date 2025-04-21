package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

/**
 * @author liaojc
 * @date 2024/4/10 11:28
 */
@ApiModel("模糊字段映射集合对象")
public class ModuleFieldForm implements Serializable {

    @ApiModelProperty("模糊查询字段")
    private String fieldSelect;

    public String getFieldSelect() {
        return fieldSelect;
    }

    public ModuleFieldForm setFieldSelect(String fieldSelect) {
        this.fieldSelect = fieldSelect;
        return this;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("fieldSelect", fieldSelect)
                .toString();
    }
}
