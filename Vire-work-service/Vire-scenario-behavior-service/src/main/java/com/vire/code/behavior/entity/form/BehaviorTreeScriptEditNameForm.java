package com.vire.code.behavior.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class BehaviorTreeScriptEditNameForm {

    @ApiModelProperty(value = "行为ID", required = true)
    @NotNull(message = "行为树ID不能为空")
    private Long id;

    @ApiModelProperty(value = "名称")
    @NotBlank(message = "脚本不能为空")
    private String name;

    @ApiModelProperty(value = "标签")
    private List<String> tags;

    @ApiModelProperty(value = "路径")
    @NotBlank(message = "url不能为空")
    private String minioPath;

}
