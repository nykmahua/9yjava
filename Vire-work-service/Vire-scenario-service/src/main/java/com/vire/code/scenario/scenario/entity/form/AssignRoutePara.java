package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/11 14:21
 */
@Data
@ApiModel("分配路径到平台")
public class AssignRoutePara {
    @ApiModelProperty("想定id")
    @NotNull
    private Long scenarioId;
    @NotBlank
    private String routeName;
    @NotBlank
    private String platformName;
}
