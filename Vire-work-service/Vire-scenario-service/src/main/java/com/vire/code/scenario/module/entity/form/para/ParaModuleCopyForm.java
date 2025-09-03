package com.vire.code.scenario.module.entity.form.para;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;


@Data
@ApiModel(value = "复制模型")
public class ParaModuleCopyForm {

    @ApiModelProperty(value = "新模型名称")
    @NotBlank(message = "新模型名称不可为空")
    private String newName;

}
