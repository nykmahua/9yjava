package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

@Data
public class ModelConfigRestoreRequest {

    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不可为空")
    private Long libraryId;

    @ApiModelProperty(value = "类型")
    private Set<String> types;

}
