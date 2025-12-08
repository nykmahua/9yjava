package com.vire.code.behavior.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class BehaviorCategoryTagModifyRequest {

    @ApiModelProperty(value = "节点ID", required = true)
    @NotNull(message = "节点ID不能为空")
    private Long id;

    @ApiModelProperty(value = "标签", required = false)
    private List<String> tags;

}
