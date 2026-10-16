package com.vire.code.scenario.plugin.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 网页插件上传参数。
 */
@Data
public class WebPluginUploadRequest {

    @NotBlank(message = "插件名称不能为空")
    @Size(max = 100, message = "插件名称不能超过100个字符")
    @ApiModelProperty(value = "插件名称", required = true)
    private String name;

    @Size(max = 1000, message = "功能描述不能超过1000个字符")
    @ApiModelProperty("功能描述")
    private String description;

    @NotNull(message = "插件文件不能为空")
    @ApiModelProperty(value = "插件文件", required = true)
    private MultipartFile file;
}
