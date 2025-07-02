package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class RadarUpdateForm {

    @ApiModelProperty(value = "随机ID")
    private String randomId;

    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不能为空")
    private Long libraryId;
    @ApiModelProperty(value = "组件sourceFile")
    @NotBlank(message = "组件相对路径不能为空")
    private String modulePath;
    @ApiModelProperty(value = "目标特性名")
    @NotBlank(message = "目标特性名不能为空")
    private String tgtSig;
    @ApiModelProperty(value = "修改后的目标文本内容")
    private String text;

}
