package com.vire.code.scenario.module.entity.form;

import com.vire.code.entity.form.BaseQueryForm;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * @author liaojc
 * @date 2024/4/10 11:21
 */
@ApiModel(value = "模型字段映射分页对象")
public class ModuleFieldPageForm extends BaseQueryForm {
    @ApiModelProperty("模糊查询字段")
    private String fieldSelect;

    public String getFieldSelect() {
        return fieldSelect;
    }

    public ModuleFieldPageForm setFieldSelect(String fieldSelect) {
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
