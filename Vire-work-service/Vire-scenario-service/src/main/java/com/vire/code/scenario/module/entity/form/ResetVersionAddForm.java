package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/17 10:14
 */
@Data
@ApiModel(value = "模型库版本回退")
public class ResetVersionAddForm {

    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不能为空")
    private Long libraryId;

    @ApiModelProperty(value = "回退版本ID")
    @NotNull(message = "回退版本ID不能为空")
    private Long targetVersionId;

}
