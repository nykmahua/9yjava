package com.vire.code.scenario.module.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "模型回退请求")
public class ModelRollbackRequest {

    @ApiModelProperty(value = "库ID")
    @NotNull(message = "库ID不能为空")
    private Long libraryId;

    @ApiModelProperty(value = "模型ID")
    @NotNull(message = "模型ID不能为空")
    private Long modelId;

    @ApiModelProperty(value = "commit哈希")
    @NotBlank(message = "commit哈希不可为空")
    private String commitHash;

}
