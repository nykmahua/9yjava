package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;

@Builder
@Data
public class ModelFileContentModifyRequest {

    @ApiModelProperty(value = "库ID", required = true)
    private Long libraryId;

    @ApiModelProperty(value = "文件路径", required = true)
    @NotBlank(message = "文件路径不可为空")
    private String sourceFile;

    @ApiModelProperty(value = "文件内容")
    private String content;

    @ApiModelProperty(value = "依赖文件")
    private Map<String, String> dependencies;

}
