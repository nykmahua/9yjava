package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/11 16:07
 */
@Data
public class TroopFormationAddToScenarioReqName {


    @ApiModelProperty(value = "编组id", required = true)
    @NotNull(message = "relationId不能为空")
    private Long relationId;

    @ApiModelProperty(value = "编组后缀编号", required = true)
    @NotBlank(message = "编组后缀编号不能为空")
    private String namePrefix;


}
