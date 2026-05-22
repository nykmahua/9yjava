package com.vire.code.behavior.entity.form.v2.node.library;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

@Data
public class NodeLibraryImportRequest {

    @ApiModelProperty(value = "文件")
    @NotNull(message = "文件不能为空")
    private MultipartFile[] files;

    @ApiModelProperty(value = "组ID")
    @NotNull(message = "组ID不能为空")
    private Long groupId;
}
