package com.vire.code.scenario.module.entity.form;

import com.vire.code.scenario.scenario.entity.dto.ModelLibraryConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ModelConfigSetRequest {

    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不可为空")
    private Long libraryId;

    @ApiModelProperty(value = "参数配置")
    private ModelLibraryConfig.ParamConfig.Param param;

}
