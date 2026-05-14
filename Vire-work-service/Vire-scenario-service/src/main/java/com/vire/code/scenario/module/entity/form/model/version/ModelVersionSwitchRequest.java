package com.vire.code.scenario.module.entity.form.model.version;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ModelVersionSwitchRequest {

    @ApiModelProperty(value = "模型库ID")
    private Long libraryId;

    @ApiModelProperty(value = "切换版本ID")
    private Long versionId;
}
