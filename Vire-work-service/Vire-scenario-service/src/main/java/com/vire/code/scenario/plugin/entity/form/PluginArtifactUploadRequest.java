package com.vire.code.scenario.plugin.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

@Data
public class PluginArtifactUploadRequest {

    @NotNull(message = "请选择插件制品组")
    @ApiModelProperty(value = "插件制品组ID", required = true)
    private Long groupId;

    @NotNull(message = "请选择上传的文件")
    @ApiModelProperty(value = "插件制品文件", required = true)
    private MultipartFile file;

}
