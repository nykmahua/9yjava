package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ModelFileContentModifyRequest {

    @ApiModelProperty(value = "库ID", required = true)
    private Long libraryId;

    @ApiModelProperty(value = "文件路径", required = true)
    @NotBlank(message = "文件路径不可为空")
    private String sourceFile;

    @ApiModelProperty(value = "文件内容")
    private String content;

}
