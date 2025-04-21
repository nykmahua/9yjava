package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Objects;

/**
 * @author liaojc
 * @date 2024/4/10 11:21
 */
@ApiModel(value = "模型字段映射")
public class ModuleFieldVo {

    @ApiModelProperty(value = "字段")
    private String name;
    @ApiModelProperty(value = "中文")
    private String label;


    public String getName() {
        return name;
    }

    public ModuleFieldVo setName(String name) {
        this.name = name;
        return this;
    }

    public String getLabel() {
        return label;
    }

    public ModuleFieldVo setLabel(String label) {
        this.label = label;
        return this;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("name", name)
                .append("label", label)
                .toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ModuleFieldVo that = (ModuleFieldVo) o;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
