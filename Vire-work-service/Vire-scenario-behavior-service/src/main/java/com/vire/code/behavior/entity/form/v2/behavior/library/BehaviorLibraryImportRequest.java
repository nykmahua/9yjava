package com.vire.code.behavior.entity.form.v2.behavior.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "导入行为库模型")
public class BehaviorLibraryImportRequest {

    @ApiModelProperty(value = "文件")
    @NotEmpty(message = "文件不能为空")
    private MultipartFile[] files;

    @ApiModelProperty(value = "行为组ID")
    @NotNull(message = "组ID不能为空")
    private Long groupId;
}
