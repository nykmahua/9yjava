package com.vire.code.behavior.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * minio修改文件内容请求类
 */
@ApiModel("minio修改文件内容请求类")
@Data
public class EditMinioFileContentReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("minio文件地址")
    @NotBlank(message = "文件地址不能为空")
    private String minioPath;

    @ApiModelProperty("文件内容")
    @NotBlank(message = "文件内容不能为空")
    private String content;


}
