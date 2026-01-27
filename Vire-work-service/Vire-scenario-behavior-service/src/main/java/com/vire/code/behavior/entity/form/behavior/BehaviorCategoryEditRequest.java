package com.vire.code.behavior.entity.form.behavior;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class BehaviorCategoryEditRequest {

    @ApiModelProperty(value = "行为树ID")
    @NotNull(message = "行为树ID不能为空")
    private Long id;

    @ApiModelProperty(value = "行为树名称")
    @NotBlank(message = "行为树名称不能为空")
    private String name;

    @ApiModelProperty(value = "标签")
    private List<String> tags;

    @ApiModelProperty(value = "节点类型")
    @NotBlank(message = "节点类型不能为空")
    private String nodeType;
}
