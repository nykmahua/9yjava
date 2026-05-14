package com.vire.code.scenario.module.entity.form.model.version;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ModelVersionReleaseRequest {

    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID")
    private Long libraryId;

    @ApiModelProperty(value = "版本名称")
    private String versionName;
}
