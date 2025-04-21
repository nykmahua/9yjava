package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import org.apache.commons.lang3.builder.ToStringBuilder;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 编辑表单对象
 * </p>
 *
 * @author vire
 * @since 2024-03-28 10:47:18
 */
@ApiModel(value = "模型版本编辑对象", description = "模型版本编辑对象")
public class ModelOperationLogEditForm implements Serializable {

    private static final long serialVersionUID = 1L;
    @NotNull(message = "id不能为空")
    private Long id;

    private String description;

    public Long getId() {
        return id;
    }

    public ModelOperationLogEditForm setId(Long id) {
        this.id = id;
        return this;
    }


    public String getDescription() {
        return description;
    }

    public ModelOperationLogEditForm setDescription(String description) {
        this.description = description;
        return this;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("id", id)
                .append("description", description)
                .toString();
    }
}
