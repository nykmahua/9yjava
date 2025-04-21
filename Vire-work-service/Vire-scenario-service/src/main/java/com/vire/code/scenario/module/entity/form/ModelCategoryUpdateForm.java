package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author liaojc
 * @date 2024/3/22 9:53
 */
@ApiModel("模型分类修改")
@Data
public class ModelCategoryUpdateForm {

    @ApiModelProperty(value = "父级节点ID", required = true)
    @NotNull(message = "节点ID不能为空")
    private Long id;

    @ApiModelProperty(value = "分类名称", required = true)
    @NotNull(message = "待修改的分类名称不能为空")
    private String categoryName;

}
