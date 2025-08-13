package com.vire.code.base.feign.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MinioFileCopyRequest {

    @ApiModelProperty(value = "源文件ID")
    long fileId;

    @ApiModelProperty(value = "目标文件桶")
    private String bucket;

    @ApiModelProperty(value = "目标文件名")
    private String fileName;

}
