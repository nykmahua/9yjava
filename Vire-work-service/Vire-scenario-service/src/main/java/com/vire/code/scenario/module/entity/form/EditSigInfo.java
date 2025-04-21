package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuql
 * @description:
 * @date 2024/5/8 14:35
 */
@Data
@ApiModel("目标特性RCS")
public class EditSigInfo {
    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不能为空")
    private Long libraryId;
    @NotNull(message = "平台模型ID不能为空")
    private Long platformModelId;
    @ApiModelProperty(value = "组件sourceFile")
    @NotNull(message = "平台模型ID")
    private String modulePath;
    @ApiModelProperty(value = "目标特性类型")
    @NotBlank(message = "目标特性类型不能为空")
    private String tgtSigType;
    @ApiModelProperty(value = "目标特性名称")
    @NotBlank(message = "目标特性名称不能为空")
    private String tgtSigName;
    @NotBlank(message = "目标特性参数不能为空")
    private String jsonData;
}
