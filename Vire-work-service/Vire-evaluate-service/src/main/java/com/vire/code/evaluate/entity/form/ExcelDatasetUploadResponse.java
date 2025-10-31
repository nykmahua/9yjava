package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

@Data
public class ExcelDatasetUploadResponse {
    @ApiModelProperty(value = "文件ID")
    private Long fileId;
    @ApiModelProperty(value = "数据项")
    private Set<String> items;
}
